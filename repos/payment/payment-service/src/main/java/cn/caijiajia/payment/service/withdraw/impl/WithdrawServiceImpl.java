package cn.caijiajia.payment.service.withdraw.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IWithdrawPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawApplyPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawApplyPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.WithdrawQueryPayGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.WithdrawConfig;
import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.WithdrawStepEnum;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawContext;
import cn.caijiajia.payment.domain.bo.common.task.WithdrawTaskInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawPayInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawPayeeInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.service.withdraw.IWithdrawService;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class WithdrawServiceImpl implements IWithdrawService {

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private TaskExecutorService taskExecutorService;

    @Autowired
    private ITransService transService;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IWithdrawPayGwClient withdrawPayGwClient;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Override
    public WithdrawApplyOutput apply(WithdrawApplyInput withdrawApplyInput) {
        // 1.参数校验
        validationWithdrawApplyInput(withdrawApplyInput);

        // 2.幂等
        WithdrawTransInfo withdrawTransInfo = withdrawApplyInput.getWithdrawTransInfo();
        transactionIdempotent(withdrawTransInfo.getBizSerial());

        // 3.落payment_trans
        saveApply(withdrawApplyInput);

        try {

            // 4.组装任务执行参数
            WithdrawApplyContext withdrawApplyContext = assembleWithdrawApplyContextParam(withdrawApplyInput);

            // 5.执行代收任务
            WithdrawTaskInput withdrawTaskInput = WithdrawTaskInput.builder()
                    .withdrawApplyContext(withdrawApplyContext)
                    .build();
            taskExecutorService.executeWithdrawTask(withdrawTaskInput);

        } catch (Exception e) {
            String bizSerial = withdrawTransInfo.getBizSerial();

            PaymentTransInfo record = new PaymentTransInfo();
            record.setThirdPartyMessage("提现任务执行异常");
            record.setThirdPartyCode("99999");
            record.setResult(TransResultStatus.FAILED.name());
            paymentTransService.updateTradeResultBizSerialTransType(TransType.WITHDRAW, bizSerial, record, false);

            log.error("Withdraw apply 异常", bizSerial, e);
        }

        // 6.查询代收结果
        PaymentTransInfo paymentTransInfoDB = paymentTransService.getByBizSerialTransType(withdrawTransInfo.getBizSerial(), TransType.WITHDRAW);

        // 7.build resp bo
        return buildApplyResponse(paymentTransInfoDB);
    }

    @Override
    public WithdrawChannelApplyOutput applyChannel(WithdrawChannelApplyInput withdrawChannelApplyInput) {
        // 1.幂等
        WithdrawTransInfo withdrawTransInfo = withdrawChannelApplyInput.getWithdrawTransInfo();
        List<TransLogInfo> transLogInfoList = transService.listBizSerialTransTypeDesc(withdrawTransInfo.getBizSerial(), TransType.WITHDRAW);
        if (!CollectionUtils.isEmpty(transLogInfoList)) {
            return WithdrawChannelApplyOutput.buildTransLogInfo2This(transLogInfoList.get(0));
        }

        // 2.落 trans_log
        TransLogInfo transLogInfo = insertTransLog(withdrawChannelApplyInput);

        // 3.提现申请
        doWithdraw(withdrawChannelApplyInput, transLogInfo);

        // 4.结果
        WithdrawChannelApplyOutput withdrawChannelApplyOutput = WithdrawChannelApplyOutput.buildTransLogInfo2This(transLogInfo);
        return withdrawChannelApplyOutput;
    }


    @Override
    public WithdrawResultQueryOutput resultQuery(WithdrawResultQueryInput withdrawResultQueryInput) {
        // 1.查库
        List<TransLogInfo> transLogInfoList = transService.listBizSerialTransTypeDesc(withdrawResultQueryInput.getBizSerial(), TransType.WITHDRAW);
        if (CollectionUtils.isEmpty(transLogInfoList)
                || transLogInfoList.size() > 1) {
            // 代付场景中 bizSerial 和 trans_log 是一对一的关系
            WithdrawResultQueryOutput withdrawResultQueryOutput = new WithdrawResultQueryOutput();
            withdrawResultQueryOutput.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            withdrawResultQueryOutput.setThirdPartyMessage("DB 数据异常");
            return withdrawResultQueryOutput;
        }

        TransLogInfo transLogInfoDB = transLogInfoList.get(0);
        if (PayUtils.isFinalStatus(transLogInfoDB.getResult())) {
            // 终态
            WithdrawResultQueryOutput withdrawResultQueryOutput = new WithdrawResultQueryOutput();
            withdrawResultQueryOutput.mapTransLogInfo2This(transLogInfoDB);
            return withdrawResultQueryOutput;
        }

        // 2.查渠道方
        WithdrawQueryPayGwResponse withdrawQueryPayGwResponse = doResultQuery(transLogInfoDB, withdrawResultQueryInput);

        // 3.处理查询结果
        TransResultStatus transResultStatusEnum = TransResultStatus.UNKNOWN;
        if (PayUtils.isFinalStatus(withdrawQueryPayGwResponse.getTransResultStatusEnum())) {
            // 更新 trans_log
            // response --> updateTransLog
            TransLogInfo updateRecord = withdrawQueryPayGwResponse2UpdateTransLog(withdrawQueryPayGwResponse, transLogInfoDB.getExtend());
            // primary key
            updateRecord.setTransSerial(transLogInfoDB.getTransSerial());

            if (transService.updateFinalResultByPrimaryKey(updateRecord, false) > 0) {
                // 更新成功
                transResultStatusEnum = withdrawQueryPayGwResponse.getTransResultStatusEnum();
            }
        }

        // 4.构建 service response
        WithdrawResultQueryOutput withdrawResultQueryOutput = new WithdrawResultQueryOutput();
        BeanUtils.copyProperties(withdrawQueryPayGwResponse, withdrawResultQueryOutput);
        withdrawResultQueryOutput.setTransResultStatusEnum(transResultStatusEnum);
        return withdrawResultQueryOutput;
    }

    private TransLogInfo withdrawQueryPayGwResponse2UpdateTransLog(WithdrawQueryPayGwResponse withdrawQueryPayGwResponse, JSONObject sourceExtend) {
        TransLogInfo record = new TransLogInfo();
        record.setResult(withdrawQueryPayGwResponse.getTransResultStatusEnum());
        record.setThirdPartySerial(withdrawQueryPayGwResponse.getThirdPartySerial());
        record.setMessage(withdrawQueryPayGwResponse.getThirdPartyMessage());

        String thirdPartyCode = withdrawQueryPayGwResponse.getThirdPartyCode();
        try {
            record.setCode(Integer.valueOf(thirdPartyCode));
        } catch (Exception e) {
            log.warn("userPayResultQuery respCode={} convert error", withdrawQueryPayGwResponse.getThirdPartyCode(), e);
        }

        // 扩展字段
        if (!StringUtils.isBlank(thirdPartyCode)) {
            if (Objects.isNull(sourceExtend)) {
                sourceExtend = new JSONObject();
            }
            sourceExtend.put(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE, thirdPartyCode);
            record.setExtend(sourceExtend);
        }

        return record;
    }

    private WithdrawQueryPayGwResponse doResultQuery(TransLogInfo transLogInfoDB, WithdrawResultQueryInput withdrawResultQueryInput) {

        // 1.代付申请参数组装
        WithdrawQueryPayGwRequest withdrawQueryPayGwRequest = new WithdrawQueryPayGwRequest();
        // 请求参数填充
        WithdrawQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new WithdrawQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setThirdPartyMerchSerial(transLogInfoDB.getMerchSerial());

        // 商户号配置信息
        String merchId = transLogInfoDB.getMerchId();
        ThirdPartyChannel thirdPartyChannel = ThirdPartyChannel.valueOf(transLogInfoDB.getThirdPartyChannel());
        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name());
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, merchId);
        WithdrawQueryPayGwRequest.MerchInfo merchInfo = new WithdrawQueryPayGwRequest.MerchInfo();
        merchInfo.setMerchId(merchId);
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));
        thirdChannelForm.setMerchInfo(merchInfo);
        withdrawQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);

        WithdrawConfig.PayGwConfig payGwConfig = paymentConfigs.getWithdrawConfig().getPayGwConfig(thirdPartyChannel, thirdPartyChannel, WithdrawStepEnum.QUERY);
        withdrawQueryPayGwRequest.setAppId(payGwConfig.getAppId());
        withdrawQueryPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 2.查询交易结果从渠道方
        WithdrawQueryPayGwResponse withdrawQueryPayGwResponse = withdrawPayGwClient.withdrawQuery(withdrawQueryPayGwRequest);

        // 3.刷新交易状态
        refreshTransResultStatus(withdrawQueryPayGwResponse, thirdPartyChannel, transLogInfoDB.getCreatedAt());

        return withdrawQueryPayGwResponse;
    }

    /**
     * 刷新交易状态
     *
     * @param withdrawQueryPayGwResponse
     * @param thirdPartyChannel
     * @param createdAt
     */
    private void refreshTransResultStatus(WithdrawQueryPayGwResponse withdrawQueryPayGwResponse, ThirdPartyChannel thirdPartyChannel, Date createdAt) {

        WithdrawConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getWithdrawConfig().getThirdPartyChannelConfig(thirdPartyChannel);
        if (TransResultStatus.NOT_FOUND.equals(withdrawQueryPayGwResponse.getTransResultStatusEnum())) {
            // not found

            if (thirdPartyChannelConfig == null
                    || thirdPartyChannelConfig.getNotFoundRetryTimeInterval() <= 0) {
                withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
                return;
            }

            int notFoundRetryTimeIntervalMinute = thirdPartyChannelConfig.getNotFoundRetryTimeInterval();
            if (retryNotFound(createdAt, notFoundRetryTimeIntervalMinute)) {
                // unknown
                withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            } else {
                // failed
                withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            }
            return;
        }

        if (TransResultStatus.UNKNOWN.equals(withdrawQueryPayGwResponse.getTransResultStatusEnum())) {
            // unknown

            if (thirdPartyChannelConfig == null
                    || thirdPartyChannelConfig.getUnknownRetryTimeInterval() <= 0) {
                withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
                return;
            }

            int unknownRetryTimeInterval = thirdPartyChannelConfig.getUnknownRetryTimeInterval();
            if (retryUnknown(createdAt, unknownRetryTimeInterval)) {
                // unknown
                withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            } else {
                // failed
                withdrawQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            }
        }
    }

    /**
     * unknown是否继续查询
     *
     * @param createdAt
     * @param unknownRetryTimeIntervalMinute
     * @return
     */
    private boolean retryUnknown(Date createdAt, int unknownRetryTimeIntervalMinute) {
        if (createdAt == null
                || unknownRetryTimeIntervalMinute <= 0) {
            return true;
        }

        // 交易创建时间
        DateTime createdTime = new DateTime(createdAt);
        return createdTime.plusMinutes(unknownRetryTimeIntervalMinute).isAfterNow();
    }

    /**
     * not found是否继续查询
     *
     * @param createdAt
     * @param notFoundRetryTimeIntervalMinute
     * @return
     */
    private boolean retryNotFound(Date createdAt, int notFoundRetryTimeIntervalMinute) {
        if (createdAt == null
                || notFoundRetryTimeIntervalMinute <= 0) {
            return true;
        }

        // 交易创建时间
        DateTime createdTime = new DateTime(createdAt);
        return createdTime.plusMinutes(notFoundRetryTimeIntervalMinute).isAfterNow();
    }

    private void doWithdraw(WithdrawChannelApplyInput withdrawChannelApplyInput, TransLogInfo transLogInfoDB) {

        WithdrawTransInfo withdrawTransInfo = withdrawChannelApplyInput.getWithdrawTransInfo();
        String bizSerial = withdrawTransInfo.getBizSerial();
        PaymentTransInfo paymentTransInfoDB = paymentTransService.getByBizSerialTransType(bizSerial, TransType.WITHDRAW);
        String result = paymentTransInfoDB.getResult();
        if (!StringUtils.isBlank(result)
                && PayUtils.isFinalStatus(TransResultStatus.valueOf(result))) {
            return;
        }

        // 1.交易更新为提现中状态
        updatePaymentTransPrepare2Unknown(withdrawChannelApplyInput);

        // 2.代付申请参数组装
        WithdrawApplyPayGwRequest withdrawApplyPayGwRequest = new WithdrawApplyPayGwRequest();
        // 请求参数填充
        WithdrawApplyPayGwRequest.ThirdChannelForm thirdChannelForm = buildWithdrawGwThirdChannelForm(withdrawChannelApplyInput);
        withdrawApplyPayGwRequest.setThirdChannelForm(thirdChannelForm);
        // 渠道信息
        WithdrawChannelInfo withdrawChannelInfo = withdrawChannelApplyInput.getWithdrawChannelInfo();
        ThirdPartyChannel thirdPartyChannel = withdrawChannelInfo.getThirdPartyChannel();
        WithdrawConfig.PayGwConfig payGwConfig = paymentConfigs.getWithdrawConfig().getPayGwConfig(thirdPartyChannel, thirdPartyChannel, WithdrawStepEnum.APPLY);
        withdrawApplyPayGwRequest.setAppId(payGwConfig.getAppId());
        withdrawApplyPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 3.代付申请
        WithdrawApplyPayGwResponse withdrawApplyPayGwResponse = withdrawPayGwClient.withdrawApply(withdrawApplyPayGwRequest);

        // 4.同步更新代收结果信息到 trans_log
        if (PayUtils.isFinalStatus(withdrawApplyPayGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            TransLogInfo updateTransLogInfo = buildTransLogInfoWithdrawPayGwResponse(withdrawTransInfo.getTransLogTransSerialFullParam(), withdrawApplyPayGwResponse, transLogInfoDB);
            transLogRepository.updateByPrimaryKeySelective(updateTransLogInfo);
        }
    }

    /**
     * 同步响应终态
     */
    private TransLogInfo buildTransLogInfoWithdrawPayGwResponse(String transSerial, WithdrawApplyPayGwResponse withdrawApplyPayGwResponse, TransLogInfo sourceTransLogInfo) {
        TransLogInfo updateTransLogInfo = new TransLogInfo();
        updateTransLogInfo.setTransSerial(transSerial);
        updateTransLogInfo.setResult(withdrawApplyPayGwResponse.getTransResultStatusEnum());
        updateTransLogInfo.setThirdPartySerial(withdrawApplyPayGwResponse.getThirdPartySerial());
        try {
            updateTransLogInfo.setCode(Integer.valueOf(withdrawApplyPayGwResponse.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("build TransLogInfo WithdrawPayGwResponse transSerial={} code={}", transSerial, withdrawApplyPayGwResponse.getThirdPartyCode(), e);
        }
        // 扩展字段
        String thirdPartyCode = withdrawApplyPayGwResponse.getThirdPartyCode();
        if (!StringUtils.isBlank(thirdPartyCode)
                && !Objects.isNull(sourceTransLogInfo)) {
            JSONObject jsonObjectExtend = sourceTransLogInfo.fetchExtend();
            jsonObjectExtend.put(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE, thirdPartyCode);
            updateTransLogInfo.setExtend(jsonObjectExtend);
        }
        updateTransLogInfo.setMessage(withdrawApplyPayGwResponse.getThirdPartyMessage());
        return updateTransLogInfo;
    }

    private WithdrawApplyPayGwRequest.ThirdChannelForm buildWithdrawGwThirdChannelForm(WithdrawChannelApplyInput withdrawChannelApplyInput) {
        WithdrawApplyPayGwRequest.ThirdChannelForm thirdChannelForm = new WithdrawApplyPayGwRequest.ThirdChannelForm();

        // 交易信息
        WithdrawTransInfo withdrawTransInfo = withdrawChannelApplyInput.getWithdrawTransInfo();
        WithdrawApplyPayGwRequest.PayTransInfo payTransInfo = new WithdrawApplyPayGwRequest.PayTransInfo();
        payTransInfo.setThirdPartyMerchSerial(withdrawTransInfo.getThirdPartyMerchSerialFullParam());
        payTransInfo.setAmount(withdrawTransInfo.getAmount());
        thirdChannelForm.setPayTransInfo(payTransInfo);

        // 收款人账户信息
        WithdrawPayeeInfo withdrawPayeeInfo = withdrawChannelApplyInput.getWithdrawPayeeInfo();
        if (!Objects.isNull(withdrawPayeeInfo)) {
            WithdrawApplyPayGwRequest.PayPayeeInfo payPayeeInfo = new WithdrawApplyPayGwRequest.PayPayeeInfo();
            payPayeeInfo.setPayeeCardNo(withdrawPayeeInfo.getPayeeCardNo());
            payPayeeInfo.setPayeeCardName(withdrawPayeeInfo.getPayeeName());
            payPayeeInfo.setPayeeBankName(withdrawPayeeInfo.getPayeeBankName());
            payPayeeInfo.setBankBranchCode(withdrawPayeeInfo.getBankBranchCode());
            thirdChannelForm.setPayPayeeInfo(payPayeeInfo);
        }

        // 商户号信息
        WithdrawApplyPayGwRequest.MerchInfo merchInfo = assemMerchInfo(withdrawChannelApplyInput.getWithdrawChannelInfo());
        thirdChannelForm.setMerchInfo(merchInfo);

        return thirdChannelForm;
    }

    private WithdrawApplyPayGwRequest.MerchInfo assemMerchInfo(WithdrawChannelInfo withdrawChannelInfo) {

        WithdrawApplyPayGwRequest.MerchInfo merchInfo = new WithdrawApplyPayGwRequest.MerchInfo();
        merchInfo.setMerchId(withdrawChannelInfo.getMerchId());
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(withdrawChannelInfo.getMerchantIdInfoFullParam()));
        //======================以下苏商新增==============
        merchInfo.setChannelAccountNo(withdrawChannelInfo.getChannelAccountNo());
        merchInfo.setChannelMemberNo(withdrawChannelInfo.getChannelMemberNo());
        return merchInfo;
    }

    /**
     * 交易更新为出款状态，PREPARE -> UNKNOWN
     */
    private void updatePaymentTransPrepare2Unknown(WithdrawChannelApplyInput withdrawChannelApplyInput) {
        // 渠道信息
        WithdrawChannelInfo withdrawChannelInfo = withdrawChannelApplyInput.getWithdrawChannelInfo();
        // 交易信息
        WithdrawTransInfo withdrawTransInfo = withdrawChannelApplyInput.getWithdrawTransInfo();
        // 1.交易更新为出款状态
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.UNKNOWN.name());
        record.setThirdPartyChannel(withdrawChannelInfo.getThirdPartyChannel().name());
        record.setThirdPartyMerchSerial(withdrawTransInfo.getThirdPartyMerchSerialFullParam());
        record.setThirdPartyMerchId(withdrawChannelInfo.getMerchId());

        if (paymentTransService.updatePrepareBizSerialTransTypeSelect(withdrawTransInfo.getBizSerial(), TransType.WITHDRAW, record) <= 0) {
            // 更新失败
            throw new CjjServerException(ErrorRspCodeEnum.WITHDRAW_DATA_UPDATE_ERROR.getCode(), ErrorRspCodeEnum.WITHDRAW_DATA_UPDATE_ERROR.getMsg());
        }
    }

    /**
     * 落 trans_log
     *
     * @param withdrawChannelApplyInput
     * @return
     */
    private TransLogInfo insertTransLog(WithdrawChannelApplyInput withdrawChannelApplyInput) {

        // 交易信息
        WithdrawTransInfo withdrawTransInfo = withdrawChannelApplyInput.getWithdrawTransInfo();
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(withdrawTransInfo.getPaymentTransOrderNoFullParam());
        transLogInfo.setOrderNo(withdrawTransInfo.getPaymentTransOrderNoFullParam());
        transLogInfo.setTransType(TransType.WITHDRAW);
        if (!StringUtils.isBlank(withdrawTransInfo.getTransactionChannelSource())) {
            transLogInfo.setTransactionChannelSource(withdrawTransInfo.getTransactionChannelSource());
        }

        Long amount = withdrawTransInfo.getAmount();
        if (amount <= Integer.MAX_VALUE) {
            transLogInfo.setAmount(amount.intValue());
        }
        transLogInfo.setLargeAmount(amount);
        transLogInfo.setBizSerial(withdrawTransInfo.getBizSerial());
        transLogInfo.setResult(TransResultStatus.UNKNOWN);
        transLogInfo.setMerchDate(withdrawTransInfo.getTransDate());
        transLogInfo.setMerchSerial(withdrawTransInfo.getThirdPartyMerchSerialFullParam());

        // 渠道信息
        WithdrawChannelInfo withdrawChannelInfo = withdrawChannelApplyInput.getWithdrawChannelInfo();
        transLogInfo.setMerchId(withdrawChannelInfo.getMerchId());
        transLogInfo.setThirdPartyChannel(withdrawChannelInfo.getThirdPartyChannel().name());
        transLogInfo.setRealChannel(withdrawChannelInfo.getThirdPartyChannel());

        // 收款信息
        WithdrawPayeeInfo withdrawPayeeInfo = withdrawChannelApplyInput.getWithdrawPayeeInfo();
        if (!Objects.isNull(withdrawPayeeInfo)) {
            transLogInfo.setCardNo(withdrawPayeeInfo.getPayeeCardNo());
        }

        // 付款信息
        WithdrawPayInfo withdrawPayInfo = withdrawChannelApplyInput.getWithdrawPayInfo();
        JSONObject extend = transLogInfo.fetchExtend();
        if (!Objects.isNull(withdrawPayInfo)) {
            extend.put(ExtendKeyCode.PAY_ACCN_BR, withdrawPayInfo);
        }

        transLogRepository.insertSelective(transLogInfo);

        withdrawTransInfo.setTransLogTransSerialFullParam(transLogInfo.getTransSerial());
        return transLogInfo;
    }

    private WithdrawApplyOutput buildApplyResponse(PaymentTransInfo paymentTransInfoDB) {

        WithdrawApplyOutput withdrawApplyOutput = WithdrawApplyOutput.mapPaymentTransInfo2This(paymentTransInfoDB);

        return withdrawApplyOutput;
    }

    private WithdrawApplyContext assembleWithdrawApplyContextParam(WithdrawApplyInput withdrawApplyInput) {

        WithdrawApplyContext withdrawApplyContext = WithdrawContext.mapWithdrawApplyInput2This(withdrawApplyInput);

        return withdrawApplyContext;
    }

    /**
     * 参数校验
     */
    private void validationWithdrawApplyInput(WithdrawApplyInput withdrawApplyInput) {

    }

    /**
     * 交易幂等
     *
     * @param bizSerial
     */
    private void transactionIdempotent(String bizSerial) {
        PaymentTransInfo paymentTransInfo = paymentTransService.getByBizSerialTransType(bizSerial, TransType.WITHDRAW);

        if (!Objects.isNull(paymentTransInfo)) {
            throw new CjjClientException(ErrorResponseConstants.DUPLICATE_REQUEST_CODE, ErrorResponseConstants.DUPLICATE_REQUEST_MESSAGE);
        }
    }

    /**
     * 保存申请交易
     *
     * @param withdrawApplyInput
     */
    private void saveApply(WithdrawApplyInput withdrawApplyInput) {

        // payment_trans order_no
        String paymentTransOrderNo = paymentSequenceService.getPaymentTransSerialNo();
        WithdrawTransInfo withdrawTransInfo = withdrawApplyInput.getWithdrawTransInfo();
        withdrawTransInfo.setPaymentTransOrderNoFullParam(paymentTransOrderNo);

        PaymentTransInfo paymentTransInfo = PaymentTransInfo.withdrawApplyInputBo2This(withdrawApplyInput);
        paymentTransService.insert(paymentTransInfo);
    }
}
