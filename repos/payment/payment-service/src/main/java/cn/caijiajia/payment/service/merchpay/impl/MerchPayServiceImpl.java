package cn.caijiajia.payment.service.merchpay.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IMerchPayPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.GetContractInfoGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.GetContractInfoGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayPayGwRequestV2;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryAccountBalanceGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryAccountBalanceGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.OpenAccountGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.OpenAccountGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.BizCodeInfoConfig;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfig;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.JointMerchPayPartyCodeEnum;
import cn.caijiajia.payment.common.constant.MerchPayStatisticsEnum;
import cn.caijiajia.payment.common.constant.MerchPayWayEnum;
import cn.caijiajia.payment.common.constant.NotifyEventEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.PayeeAccountTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.MetricsInfoNameEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.common.req.JointMerchPayDetail;
import cn.caijiajia.payment.domain.bo.common.BizCodeConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.SendNotifyInput;
import cn.caijiajia.payment.domain.bo.common.TransConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayContext;
import cn.caijiajia.payment.domain.bo.common.metrics.MetricsInfo;
import cn.caijiajia.payment.domain.bo.common.task.MerchPayTaskInput;
import cn.caijiajia.payment.domain.bo.merchpay.BizFlowCalculateMerchPayChannelBo;
import cn.caijiajia.payment.domain.bo.merchpay.BizFlowCalculateMerchPayChannelResultBo;
import cn.caijiajia.payment.domain.bo.merchpay.GetContractInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.GetContractInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelMetricsInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.GetPayChannelMetricsInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.JointMerchPayDetailInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.JointMerchPayDetailInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyChannelInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyChannelOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyResultBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayAssembleStrategyParamInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayAssembleStrategyParamOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayChannelAccountInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayChannelAccountInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayIndexStatisticsInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayIndexStatisticsOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayMergeInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayQueryBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayQueryResultBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayRateLimitInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayResultQueryInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayResultQueryOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPaySyncChannelAccountInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPaySyncChannelAccountInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayUserInfo;
import cn.caijiajia.payment.domain.bo.merchpay.OpenAccountInput;
import cn.caijiajia.payment.domain.bo.merchpay.OpenAccountOutput;
import cn.caijiajia.payment.domain.bo.merchpay.PayChannelMerchIdInfoCacheBo;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackReponse;
import cn.caijiajia.payment.domain.bo.merchpay.callback.MerchPayCallBackRequest;
import cn.caijiajia.payment.domain.dto.BpmTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.dto.TransShareLogXdPo;
import cn.caijiajia.payment.repository.manager.master.BpmRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.repository.manager.master.impl.TransLogXdRepository;
import cn.caijiajia.payment.repository.manager.master.impl.TransShareLogXdRepository;
import cn.caijiajia.payment.service.common.IBizCodeService;
import cn.caijiajia.payment.service.common.INotifyService;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.impl.BizFlowService;
import cn.caijiajia.payment.service.common.cache.MerchPayCacheService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.payment.service.common.factory.ChannelServiceFactory;
import cn.caijiajia.payment.service.common.ratelimit.IRateLimitClient;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.merchpay.convert.TransShareLogInfoConverter;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 代扣服务
 * 包含对公，对私
 *
 * @date 2021-10-31 17:00
 */
@Slf4j
@Service
public class MerchPayServiceImpl implements IMerchPayService {

    @Autowired
    private IMerchPayPayGwClient merchPayPayGwClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ITransService transService;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private IBizCodeService bizCodeService;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private TaskExecutorService taskExecutorService;

    @Autowired
    private ITransLogRepository transLogRepository;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private MerchPayCacheService merchPayCacheService;

    @Autowired
    private IRateLimitClient rateLimitClient;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private INotifyService notifyService;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private ChannelServiceFactory channelServiceFactory;

    @Autowired
    protected BizFlowClient bizFlowClient;

    @Autowired
    private BpmRepository bpmRepository;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private MulEntityDataShardingTableService merchPayMulEntityDataShardingTableService;

    @Autowired
    private TransShareLogInfoConverter transShareLogInfoConverter;

    /**
     * paychannel 及 merchId 分割符
     */
    private static final String PAYCHANNEL_MERCHID_SPILT = "-";

    @Autowired
    private TransLogXdRepository transLogXdRepository;

    @Autowired
    private TransShareLogXdRepository transShareLogXdRepository;

    @Override
    public MerchPayApplyResultBo merchPay(MerchPayApplyBo merchPayApplyBo) {
        // 参数检查
        MerchPayPayGwRequest merchPayPayGwRequest = new MerchPayPayGwRequest();
        merchPayPayGwRequest.setThirdPartyChannel(merchPayApplyBo.getThirdPartyChannel());
        merchPayPayGwRequest.setBizTypeEnumV2(BizTypeEnumV2.MERCH_PAY);
        // 业务参数
        MerchPayPayGwRequest.ThirdChannelForm thirdChannelForm = new MerchPayPayGwRequest.ThirdChannelForm();
        BeanUtils.copyProperties(merchPayApplyBo, thirdChannelForm);
        merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);

        MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPay(merchPayPayGwRequest);

        MerchPayApplyResultBo merchPayApplyResultBo = new MerchPayApplyResultBo();
        BeanUtils.copyProperties(merchPayPayGwResponse, merchPayApplyResultBo);
        return merchPayApplyResultBo;
    }

    @Override
    public MerchPayQueryResultBo merchPayQuery(MerchPayQueryBo merchPayQueryBo) {
        // 1.查库
        TransLogInfo transLogInfo = transService.getByBizSerialChannelTransType(merchPayQueryBo.getBizSerial(), merchPayQueryBo.getThirdPartyChannel(), TransType.MERCH_PAY);
        if (PayUtils.isFinalStatus(transLogInfo.getResult())) {
            // 终态
            MerchPayQueryResultBo merchPayQueryResultBo = new MerchPayQueryResultBo();
            merchPayQueryResultBo.transLogInfo2ThisForResult(transLogInfo);
            return merchPayQueryResultBo;
        }

        // 2.查渠道方
        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = queryResultFromPayChannel(transLogInfo);

        // 3.处理查询结果
        TransResultStatus transResultStatusEnum = TransResultStatus.UNKNOWN;
        if (PayUtils.isFinalStatus(merchPayQueryPayGwResponse.getTransResultStatusEnum())) {
            // 更新 trans_log
            // response --> updateTransLog
            TransLogInfo updateRecord = merchPayQueryPayGwResponse2UpdateTransLog(merchPayQueryPayGwResponse, transLogInfo.getExtend());
            // primary key
            updateRecord.setTransSerial(transLogInfo.getTransSerial());

            if (transService.updateFinalResultByPrimaryKey(updateRecord, true) > 0) {
                // 更新成功
                transResultStatusEnum = merchPayQueryPayGwResponse.getTransResultStatusEnum();
            }
        }

        // 4.构建 service response
        MerchPayQueryResultBo merchPayQueryResultBo = new MerchPayQueryResultBo();
        BeanUtils.copyProperties(merchPayQueryPayGwResponse, merchPayQueryResultBo);
        merchPayQueryResultBo.setTransResultStatusEnum(transResultStatusEnum);
        return merchPayQueryResultBo;
    }

    @Override
    public MerchPayCallBackReponse merchPayResultCallBack(MerchPayCallBackRequest merchPayCallBackRequest) {
        Args.notBlank(merchPayCallBackRequest.getThirdPartyMerchSerial(), "thirdPartyMerchSerial");
        Args.notNull(merchPayCallBackRequest.getThirdPartyChannel(), "thirdPartyChannel");

        // 1.merchSerial + thirdParty幂等，如果已经终态则不处理
        String thirdPartyMerchSerial = merchPayCallBackRequest.getThirdPartyMerchSerial();
        ThirdPartyChannel thirdPartyChannel = merchPayCallBackRequest.getThirdPartyChannel();
        PaymentTransInfo paymentTransInfo = merchPayMulEntityDataShardingTableService.getByMerchSerialChannelTransType(thirdPartyMerchSerial, thirdPartyChannel, TransType.MERCH_PAY);

        MerchPayCallBackReponse merchPayCallBackReponse = new MerchPayCallBackReponse();
        if (paymentTransInfo == null) {
            // 交易不存在
            merchPayCallBackReponse.initCallBackSuccess("交易不存在");
            return merchPayCallBackReponse;
        }

        if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()))) {
            // 交易已经终态
            merchPayCallBackReponse.initCallBackSuccess(null);
            return merchPayCallBackReponse;
        }

        if (merchPayCallBackRequest.isV2()
                && TransResultStatus.UNKNOWN.equals(TransResultStatus.valueOf(paymentTransInfo.getResult()))) {

            BizFlowReq<Object> bizFlowReq = BizFlowReq.builder()
                    .bizSerial(paymentTransInfo.getBizSerial())
                    .bizKey(BizFlowConstants.KEY_PAYMENT_MERCHPAY_V3_0_0)
                    .build();

            // 新流程需要加
            String bizFlow15Key = bizFlowService.getBizFlow15Key(bizFlowReq.getBizKey(), Objects.isNull(paymentTransInfo) ? null : paymentTransInfo.getUid());
            if (BizFlowKeyCode.MERCH_PAY_V2.getBizKey().equals(bizFlow15Key)) {
                // bizflow 1.5
                bizFlowReq.setBizKey(BizFlowKeyCode.MERCH_PAY_V2.getBizKey());
                bizFlowReq.setIgnoreNextHandleTime(true);
            }
            try {
                // todo-gzz: bizflow1.5 done
                bizFlowClient.runBizFlow(bizFlowReq);
                merchPayCallBackReponse.initCallBackSuccess(null);
            } catch (Exception e) {
                merchPayCallBackReponse.initCallBackFailed("业务处理失败");
            }
            return merchPayCallBackReponse;
        }

        // 2.表中状态为 unknown 且 回调结果为终态更新表中记录
        if (TransResultStatus.UNKNOWN.equals(TransResultStatus.valueOf(paymentTransInfo.getResult()))
                && PayUtils.isFinalStatus(merchPayCallBackRequest.getThirdPartyResult())) {
            // userPayCallBackRequest --> updatePaymentTransInfo
            PaymentTransInfo record = new PaymentTransInfo();
            record.setThirdPartyChannel(thirdPartyChannel.name());
            record.merchPayResultCallBackRequest2This(merchPayCallBackRequest, paymentTransInfo.getExtend());

            String entityType = paymentTransInfo.getEntityType();
            EntityTypeEnum entityTypeEnum = EnumUtils.getEnum(EntityTypeEnum.class, entityType);
            if (merchPayMulEntityDataShardingTableService.updateTradeResultBizSerialTransType(entityTypeEnum, TransType.MERCH_PAY, paymentTransInfo.getBizSerial(), record, false) > 0) {
                merchPayCallBackReponse.initCallBackSuccess(null);
                return merchPayCallBackReponse;
            }
        }

        merchPayCallBackReponse.initCallBackFailed("业务处理失败");
        return merchPayCallBackReponse;
    }

    @Override
    public MerchPayApplyOutput apply(MerchPayApplyInput merchPayApplyInput) {
        // 1.参数校验
        validationMerchPayApplyInput(merchPayApplyInput);

        // 2.幂等
        MerchPayTransInfo merchPayTransInfo = merchPayApplyInput.getMerchPayTransInfo();
        EntityTypeEnum entityTypeEnum = merchPayTransInfo.getEntityTypeEnum();
        transactionIdempotent(entityTypeEnum, merchPayTransInfo.getBizSerial());

        // 3.落payment_trans
        saveApply(merchPayApplyInput);

        try {

            // 4.组装任务执行参数
            MerchPayApplyContext merchPayApplyContext = assembleMerchPayApplyContextParam(merchPayApplyInput);

            // 5.执行代收任务
            MerchPayTaskInput merchPayTaskInput = MerchPayTaskInput.builder()
                    .merchPayApplyContext(merchPayApplyContext)
                    .build();
            taskExecutorService.executeMerchPayTask(merchPayTaskInput);

        } catch (CjjClientException cjjClientException) {
            String bizSerial = merchPayTransInfo.getBizSerial();
            String exceptionMessage = cjjClientException.getMessage();

            if (ErrorRspCodeEnum.ERR_CARDBIN_INVALID.getMsg().equals(exceptionMessage)
                    || ErrorResponseConstants.DEBIT_CARD_NO_INVALID_MESSAGE.equals(exceptionMessage)) {
                // 卡系统或银联不支持此银行卡 查询异常可直接失败
                PaymentTransInfo record = new PaymentTransInfo();
                record.setThirdPartyMessage(exceptionMessage);
                record.setThirdPartyCode(String.valueOf(cjjClientException.getCode()));
                record.setResult(TransResultStatus.FAILED.name());
                merchPayMulEntityDataShardingTableService.updateTradeResultBizSerialTransType(entityTypeEnum, TransType.MERCH_PAY, bizSerial, record, false);
            }

            log.error("MerchPay apply 异常, bizSerial={}", bizSerial, cjjClientException);
        } catch (Exception e) {
            log.error("MerchPay apply 异常, bizSerial={}", merchPayTransInfo.getBizSerial(), e);
        }

        // 6.查询代收结果
        PaymentTransInfo paymentTransInfoDB = merchPayMulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, merchPayTransInfo.getBizSerial(), TransType.MERCH_PAY);
        // 7.build resp bo
        return buildApplyResponse(paymentTransInfoDB);
    }

    private MerchPayApplyOutput buildApplyResponse(PaymentTransInfo paymentTransInfoDB) {

        MerchPayApplyOutput merchPayApplyOutput = MerchPayApplyOutput.mapPaymentTransInfo2This(paymentTransInfoDB);

        // 审批流信息
        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_NO_RETURN_BPM_INFO, paymentTransInfoDB.getBizCode())) {
            BpmTransDo bpmTransDo = bpmRepository.getBizDimensionBizSerial(TransType.MERCH_PAY.name(), paymentTransInfoDB.getBizSerial());
            if (!Objects.isNull(bpmTransDo)) {
                merchPayApplyOutput.setBpmTransDo(bpmTransDo);
            }
        }

        return merchPayApplyOutput;
    }

    @Override
    public MerchPayApplyChannelOutput applyChannel(MerchPayApplyChannelInput merchPayApplyChannelInput) {
        // 1.幂等
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        ThirdPartyChannel thirdPartyChannelFullParam = channelInfoBo.getThirdPartyChannelFullParam();
        List<TransLogInfo> transLogInfoList = merchPayMulEntityDataShardingTableService.listBizSerialTransTypeDesc(merchPayTransInfo.getEntityTypeEnum(), merchPayTransInfo.getBizSerial(), TransType.MERCH_PAY);
        if (!CollectionUtils.isEmpty(transLogInfoList)) {
            // 构建 MerchPayApplyChannelOutput
            return MerchPayApplyChannelOutput.buildTransLogInfo2This(transLogInfoList.get(0));
        }

        // 2.落 trans_log
        TransLogInfo transLogInfo = insertTransLog(merchPayApplyChannelInput);

        // 3.代付申请
        doMerchPay(merchPayApplyChannelInput, transLogInfo);

        // 4.结果
        MerchPayApplyChannelOutput merchPayApplyChannelOutput = MerchPayApplyChannelOutput.buildTransLogInfo2This(transLogInfo);
        return merchPayApplyChannelOutput;
    }

    @Override
    public MerchPayResultQueryOutput resultQuery(MerchPayResultQueryInput merchPayResultQueryInput) {
        // 1.查库
        EntityTypeEnum entityTypeEnum = merchPayResultQueryInput.getEntityTypeEnum();
        List<TransLogInfo> transLogInfoList = merchPayMulEntityDataShardingTableService.listBizSerialTransTypeDesc(entityTypeEnum, merchPayResultQueryInput.getBizSerial(), TransType.MERCH_PAY);
        if (CollectionUtils.isEmpty(transLogInfoList)
                || transLogInfoList.size() > 1) {
            // 代付场景中 bizSerial 和 trans_log 是一对一的关系
            MerchPayResultQueryOutput merchPayResultQueryOutput = new MerchPayResultQueryOutput();
            merchPayResultQueryOutput.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            merchPayResultQueryOutput.setThirdPartyMessage("DB 数据异常");
            return merchPayResultQueryOutput;
        }

        TransLogInfo transLogInfoDB = transLogInfoList.get(0);
        if (PayUtils.isFinalStatus(transLogInfoDB.getResult())) {
            // 终态
            MerchPayResultQueryOutput merchPayResultQueryOutput = new MerchPayResultQueryOutput();
            merchPayResultQueryOutput.mapTransLogInfo2This(transLogInfoDB);
            return merchPayResultQueryOutput;
        }

        // 2.查渠道方
        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = doMerchPayResultQuery(transLogInfoDB, merchPayResultQueryInput);

        // 3.处理查询结果
        TransResultStatus transResultStatusEnum = TransResultStatus.UNKNOWN;
        if (PayUtils.isFinalStatus(merchPayQueryPayGwResponse.getTransResultStatusEnum())) {
            // 更新 trans_log
            // response --> updateTransLog
            TransLogInfo updateRecord = merchPayQueryPayGwResponse2UpdateTransLog(merchPayQueryPayGwResponse, transLogInfoDB.getExtend());
            // primary key
            updateRecord.setTransSerial(transLogInfoDB.getTransSerial());

            if (merchPayMulEntityDataShardingTableService.updateFinalResultByPrimaryKey(entityTypeEnum, updateRecord, TransType.MERCH_PAY) > 0) {
                // 更新成功
                transResultStatusEnum = merchPayQueryPayGwResponse.getTransResultStatusEnum();
            }
        }

        // 4.构建 service response
        MerchPayResultQueryOutput merchPayResultQueryOutput = new MerchPayResultQueryOutput();
        BeanUtils.copyProperties(merchPayQueryPayGwResponse, merchPayResultQueryOutput);
        merchPayResultQueryOutput.setTransResultStatusEnum(transResultStatusEnum);
        return merchPayResultQueryOutput;
    }

    /**
     * 保存联合代付明细
     *
     * @param jointMerchPayDetailInfoInput
     * @return
     */
    @Override
    public JointMerchPayDetailInfoOutput saveJointPayDetail(JointMerchPayDetailInfoInput jointMerchPayDetailInfoInput) {
        Args.notBlank(jointMerchPayDetailInfoInput.getTransSerial(), "transSerial");
        Args.notNull(jointMerchPayDetailInfoInput.getEntityTypeEnum(), "entityTypeEnum");
        Args.notEmpty(jointMerchPayDetailInfoInput.getJointMerchPayDetailList(), "jointMerchPayDetailList");
        Args.notEmpty(jointMerchPayDetailInfoInput.getJointMerchPayConfigInfoList(), "jointMerchPayConfigInfoList");

        EntityTypeEnum entityTypeEnum = jointMerchPayDetailInfoInput.getEntityTypeEnum();
        if (!EntityTypeEnum.XD.equals(entityTypeEnum)) {
            // 目前只有小贷交易支持联合付款
            return null;
        }

        String transSerial = jointMerchPayDetailInfoInput.getTransSerial();
        // 1.幂等
        List<TransShareLogInfo> transShareLogXdPoDB = transShareLogXdRepository.listByTransLogTransSerial(transSerial, null, null);
        if (CollectionUtils.isNotEmpty(transShareLogXdPoDB)) {
            // 已存在
            return null;
        }

        // 2.查交易明细信息
        TransLogInfo transLogInfoDB = transLogXdRepository.getTransByTransSerial(transSerial);
        if (transLogInfoDB == null
                || !PayUtils.isFinalStatus(transLogInfoDB.getResult())) {
            // 交易不存在或未终态
            return null;
        }

        // 3.构建联合贷交易明细信息
        List<TransShareLogXdPo> transShareLogXdPos = buildJointMerchPayTransShareLogXdPoList(jointMerchPayDetailInfoInput, transLogInfoDB);

        // 4.保存联合代付明细
        transShareLogXdRepository.batchInsert(transShareLogXdPos);

        return new JointMerchPayDetailInfoOutput();
    }

    /**
     * 构建联合代付明细信息
     *
     * @param jointMerchPayDetailInfoInput 联合贷明细信息
     * @param transLogInfoDB               交易信息
     * @return 联合代付明细信息
     */
    private List<TransShareLogXdPo> buildJointMerchPayTransShareLogXdPoList(JointMerchPayDetailInfoInput jointMerchPayDetailInfoInput, TransLogInfo transLogInfoDB) {
        // 联合贷明细信息
        List<JointMerchPayDetail> jointMerchPayDetailList = jointMerchPayDetailInfoInput.getJointMerchPayDetailList();
        // 配置信息
        List<JointMerchPayConfigInfo> jointMerchPayConfigInfoList = jointMerchPayDetailInfoInput.getJointMerchPayConfigInfoList();
        // 构建联合贷交易明细信息 = 交易明细信息 + 配置信息
        List<JointMerchPayDetail> jointMerchPayDetailResultList = buildJointMerchPayDetail(jointMerchPayDetailList, jointMerchPayConfigInfoList);

        return transShareLogInfoConverter.mappingListTransShareLogBo2Do(jointMerchPayDetailResultList, transLogInfoDB);
    }

    @Override
    public boolean v3GraySwitch(String interfaceName, String bizCode, String uid) {
        if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_V3_INTERFACE_ID, interfaceName)) {
            // 代付老流程

            return false;
        }

        String bizCodeUidGrayValue = String.join("-", bizCode, uid);
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_V3_BIZ_CODE_UID, bizCodeUidGrayValue)) {
            // 代付新流程

            return true;
        }
        return false;
    }

    /**
     * 代付指标统计
     */
    @Override
    public MerchPayIndexStatisticsOutput indexStatistics(MerchPayIndexStatisticsInput merchPayIndexStatisticsInput) {
        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayIndexStatisticsInput.getMerchPayTransInfo();
        String bizCode = merchPayTransInfo.getBizCode();
        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayIndexStatisticsInput.getMerchPayUserInfo();
        // 收款账号信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayIndexStatisticsInput.getMerchPayPayeeInfo();

        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return MerchPayIndexStatisticsOutput.builder().build();
        }

        List<BizCodeInfoConfig.StatisticsConfigInfo> statisticsConfigInfoList = transTypeBizCodeConfig.getStatisticsConfigInfoList();
        if (CollectionUtils.isEmpty(statisticsConfigInfoList)) {
            return MerchPayIndexStatisticsOutput.builder().build();
        }

        statisticsConfigInfoList.forEach(statisticsConfigInfo -> {
            MerchPayStatisticsEnum statisticsKeyEnum = statisticsConfigInfo.getStatisticsKeyEnum();
            switch (statisticsKeyEnum) {
                case UID_COUNT_STATISTICS:
                    // 同UID笔数，自然日
                    merchPayCacheService.incrementExpireAtBizCodeCountDay(bizCode, merchPayUserInfo.getUid(), 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case UID_AMT_SUM_STATISTICS:
                    // 同UID累计金额，自然日
                    merchPayCacheService.incrementExpireAtBizCodeAmtSumDay(bizCode, merchPayUserInfo.getUid(), merchPayTransInfo.getAmount().longValue(), statisticsConfigInfo.getTimeOutDay());
                    break;
                case BIZ_CODE_AMT_SUM_STATISTICS:
                    // 同bizCode累计金额，自然日
                    merchPayCacheService.incrementExpireAtBizCodeAmtSumDay(bizCode, bizCode, merchPayTransInfo.getAmount().longValue(), statisticsConfigInfo.getTimeOutDay());
                    break;
                case PAYEE_NAME_COUNT_STATISTICS:
                    // 同收款方户名笔数，自然日
                    merchPayCacheService.incrementExpireAtBizCodeCountDay(bizCode, merchPayPayeeInfo.getPayeeName(), 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case REPEAT_TRANS_COUNT_STATISTICS:
                    // 重复交易（同账户户名&同账号&同付款金额&同备注）笔数，自然日
                    String repeatTransKeyCountDay = StringUtils.join(merchPayPayeeInfo.getPayeeName(), ":", merchPayPayeeInfo.getPayeeCardNo(), ":", merchPayTransInfo.getAmount(), ":", merchPayTransInfo.getRemark());
                    merchPayCacheService.incrementExpireAtBizCodeCountDay(bizCode, repeatTransKeyCountDay, 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case PAYEE_ACCOUNT_NO_COUNT_STATISTICS:
                    // 同收款账号笔数，自然日
                    merchPayCacheService.incrementExpireAtBizCodeCountDay(bizCode, merchPayPayeeInfo.getPayeeCardNo(), 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case PAYEE_NAME_COUNT_MUL_DAY_STATISTICS:
                    // 同收款方户名累计笔数，累计自然日
                    merchPayCacheService.incrementExpireAtBizCodeCountMulDay(bizCode, merchPayPayeeInfo.getPayeeName(), 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case REPEAT_TRANS_COUNT_MUL_DAY_STATISTICS:
                    // 重复交易（同账户户名&同账号&同付款金额&同备注）累计笔数，累计自然日
                    String repeatTransKey = StringUtils.join(merchPayPayeeInfo.getPayeeName(), ":", merchPayPayeeInfo.getPayeeCardNo(), ":", merchPayTransInfo.getAmount(), ":", merchPayTransInfo.getRemark());
                    merchPayCacheService.incrementExpireAtBizCodeCountMulDay(bizCode, repeatTransKey, 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case PAYEE_ACCOUNT_NO_COUNT_MUL_DAY_STATISTICS:
                    // 同收款账号累计笔数，累计自然日
                    merchPayCacheService.incrementExpireAtBizCodeCountMulDay(bizCode, merchPayPayeeInfo.getPayeeCardNo(), 1, statisticsConfigInfo.getTimeOutDay());
                    break;
                case BIZ_CODE_INTERCEPT_AMT_SUM_STATISTICS:
                    // 同 bizCode 拦截金额
                    if (!MerchPayWayEnum.INTERCEPT.equals(merchPayTransInfo.getMerchPayWayEnumFullParam())) {
                        // 非拦截交易
                        break;
                    }
                    LocalDateTime midNight = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
                    long millHours = ChronoUnit.HOURS.between(LocalDateTime.now(), midNight);
                    merchPayCacheService.incrementExpireAtHour(bizCode, MerchPayStatisticsEnum.BIZ_CODE_INTERCEPT_AMT_SUM_STATISTICS.getKey(), merchPayTransInfo.getAmount(), Long.valueOf(millHours).intValue());
                    break;
                default:
                    log.info("indexStatistics not support statisticsKeyEnum={}", statisticsKeyEnum.getKey());
            }
        });
        return MerchPayIndexStatisticsOutput.builder().build();
    }

    @Override
    public MerchPayAssembleStrategyParamOutput assembleStrategyParam(MerchPayAssembleStrategyParamInput merchPayAssembleStrategyParamInput) {
        // 代付策略参数
        Map<String, Object> paramMap = new HashMap<>();

        MerchPayUserInfo merchPayUserInfo = merchPayAssembleStrategyParamInput.getMerchPayUserInfo();
        paramMap.put(BizFlowFactConstants.UID, merchPayUserInfo.getUid());

        MerchPayTransInfo merchPayTransInfo = merchPayAssembleStrategyParamInput.getMerchPayTransInfo();
        // 传入sparking金额单位为：分
        paramMap.put(BizFlowFactConstants.PAY_AMOUNT, merchPayTransInfo.getAmount());
        paramMap.put(BizFlowFactConstants.BIZ_CODE, merchPayTransInfo.getBizCode());
        // bizCode 配置的渠道列表
        List<String> bizCodeChannelList = getBizCodeChannelList(merchPayTransInfo);
        paramMap.put(BizFlowFactConstants.BIZ_CODE_CHANNEL_LIST_REQUEST, bizCodeChannelList);
        // 收款账户类型
        paramMap.put(BizFlowFactConstants.ACCOUNT_TYPE_REQUEST, merchPayTransInfo.getAccountTypeEnum().name());
        // 审批标识
        paramMap.put(BizFlowFactConstants.APPROVAL_PROCESS_FLAG_REQUEST, merchPayTransInfo.isNeedApproval());
        // 交易备注信息
        paramMap.put(BizFlowFactConstants.TRANS_REMARK, merchPayTransInfo.getRemark());
        // 交易创建时间
        paramMap.put(BizFlowFactConstants.CREATED_AT_REQUEST, merchPayTransInfo.getCreatedAtFullParam());
        // 支付工具
        if (!Objects.isNull(merchPayTransInfo.getPayToolEnum())) {
            paramMap.put(BizFlowFactConstants.PAY_TOOL_ENUM, merchPayTransInfo.getPayToolEnum().getCode());
        }
        // 上游传入的支付渠道
        paramMap.put(BizFlowFactConstants.PAY_CHANNEL_REQUEST, merchPayTransInfo.getPayChannel());
        // 助贷方
        paramMap.put(BizFlowFactConstants.COLLABORATIVE_ENTITY, merchPayTransInfo.getCollaborativeEntity());
        // 主体类型
        Optional.ofNullable(merchPayTransInfo.getEntityTypeEnum())
                .ifPresent(e -> paramMap.put(BizFlowFactConstants.ENTITY_TYPE, e.name()));

        // 代付账户信息，账户余额等信息
        MerchPayChannelAccountInfoInput merchPayChannelAccountInfoInput = MerchPayChannelAccountInfoInput.builder()
                .bizCode(merchPayTransInfo.getBizCode())
                .build();
        MerchPayChannelAccountInfoOutput channelAccountInfo = getAllChannelAccountInfo(merchPayChannelAccountInfoInput);
        if (!Objects.isNull(channelAccountInfo)) {
            paramMap.put(BizFlowFactConstants.MERCH_PAY_CHANNEL_ACCOUNT_INFO, channelAccountInfo.getMerchPayChannelAccountInfoList());
        }


        // 正向交易渠道、商户号、金额、交易日期、累计退款金额、商户余额
        paramMap.put(BizFlowFactConstants.TRANS_TYPE, merchPayTransInfo.getTransType());
        // 账户余额
        paramMap.put(BizFlowFactConstants.ACCOUNT_BALANCE, merchPayTransInfo.getAccountBalance());
        // 交易日期
        paramMap.put(BizFlowFactConstants.ORIGIN_TRANS_DATE, merchPayTransInfo.getUserPayMerchDay());
        // 正向交易渠道
        paramMap.put(BizFlowFactConstants.ORIGIN_PAY_CHANNEL, merchPayTransInfo.getUserPayChannel());
        // 正向交易商户号
        paramMap.put(BizFlowFactConstants.ORIGIN_MERCHANT_ID, merchPayTransInfo.getUserPayMerchId());


        // 添加统计指标
        addStatisticsData(merchPayAssembleStrategyParamInput, paramMap);

        MerchPayAssembleStrategyParamOutput merchPayAssembleStrategyParamOutput = MerchPayAssembleStrategyParamOutput.builder()
                .paramMap(paramMap)
                .build();
        return merchPayAssembleStrategyParamOutput;
    }

    @Override
    public boolean rateLimitChannelInvoke(MerchPayRateLimitInput merchPayRateLimitInput) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        String bizCode = merchPayRateLimitInput.getBizCode();
        ThirdPartyChannel thirdPartyChannel = merchPayRateLimitInput.getThirdPartyChannel();
        BizCodeInfoConfig.RateLimitConfig rateLimitConfig = BizCodeInfoConfig.getRateLimitConfig(bizCodeInfoConfigMap, bizCode, thirdPartyChannel, TransType.MERCH_PAY);
        if (Objects.isNull(rateLimitConfig)
                || MapUtils.isEmpty(rateLimitConfig.getRateLimitKeyMap())) {
            return false;
        }

        // 不需要限流的代付方式
        List<String> noNeedRateLimitMerchPayWay = rateLimitConfig.getNoNeedRateLimitMerchPayWay();
        if (!CollectionUtils.isEmpty(noNeedRateLimitMerchPayWay)
                && noNeedRateLimitMerchPayWay.contains(merchPayRateLimitInput.getMerchPayWay())
                && MerchPayRealChannelStepEnum.APPLY.equals(merchPayRateLimitInput.getMerchPayRealChannelStepEnum())) {
            return false;
        }

        Map<MerchPayRealChannelStepEnum, String> rateLimitKeyMap = rateLimitConfig.getRateLimitKeyMap();
        String rateLimitKey = rateLimitKeyMap.get(merchPayRateLimitInput.getMerchPayRealChannelStepEnum());
        if (StringUtils.isBlank(rateLimitKey)) {
            return false;
        }

        if (!merchPayRateLimitInput.isNeedRetry()) {
            // 令牌获取失败后不需要休眠一段时间后重试，令牌获取成功返回 true,否则返回 false
            boolean reateLimitBoolean = !rateLimitClient.strictPass(rateLimitKey);
            log.info("MerchPayServiceImpl rateLimitChannelInvoke rate no retry reateLimitBoolean={}", reateLimitBoolean);
            return reateLimitBoolean;
        }

        MerchPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getMerchPayConfigV2().getThirdPartyChannelConfig(thirdPartyChannel);
        if (Objects.isNull(thirdPartyChannelConfig)) {
            return false;
        }
        int rateLimitSleepTimeMS = thirdPartyChannelConfig.getQueryRateLimitSleepTimeMS();
        int rateLimitSleepTimes = thirdPartyChannelConfig.getQueryRateLimitSleepTimes();

        if (MerchPayRealChannelStepEnum.APPLY.equals(merchPayRateLimitInput.getMerchPayRealChannelStepEnum())) {
            rateLimitSleepTimeMS = thirdPartyChannelConfig.getApplyRateLimitSleepTimeMS();
            rateLimitSleepTimes = thirdPartyChannelConfig.getApplyRateLimitSleepTimes();
        }
        int count = rateLimitSleepTimes > 0 ? rateLimitSleepTimes : 1;
        int sleepTimeMS = rateLimitSleepTimeMS > 0 ? rateLimitSleepTimeMS : 10;
        while (count-- > 0) {
            if (rateLimitClient.strictPass(rateLimitKey)) {
                // 不需要限流
                log.info("MerchPayServiceImpl rateLimitChannelInvoke no rate count={}, sleepTimeMS={}", count, sleepTimeMS);
                return false;
            }

            log.info("MerchPayServiceImpl rateLimitChannelInvoke rate retry count={}, sleepTimeMS={}", count, sleepTimeMS);
            try {
                Thread.sleep(sleepTimeMS);
            } catch (InterruptedException interruptedException) {
                log.warn("MerchPayServiceImpl rateLimitChannelInvoke sleep error", interruptedException);
            }
        }
        log.info("MerchPayServiceImpl rateLimitChannelInvoke rate count={}, sleepTimeMS={}", count, sleepTimeMS);
        return true;
    }

    @Override
    public MerchPaySyncChannelAccountInfoOutput syncChannelAccountInfo(MerchPaySyncChannelAccountInfoInput merchPaySyncChannelAccountInfoInput) {

        ThirdPartyChannel thirdPartyChannel = merchPaySyncChannelAccountInfoInput.getThirdPartyChannel();
        MerchPayConfigV2 merchPayConfigV2 = paymentConfigs.getMerchPayConfigV2();
        MerchPayConfigV2.RealChannelConfig realChannelConfigMap = merchPayConfigV2.getRealChannelConfigMap(thirdPartyChannel, thirdPartyChannel);
        if (!realChannelConfigMap.isNeedSyncChannelAccountInfo()) {
            // 不需要同步账户信息
            return new MerchPaySyncChannelAccountInfoOutput();
        }

        // 2.payment -> DB: 代付待查询余额的商户号，biz_code_config，merchant_id_info
        List<BizCodeConfig> bizCodeConfigList = bizCodeService.listEnabled4PayChannelBizType(thirdPartyChannel, BizTypeEnum.MERCH_PAY);
        Set<String> merchIdSet = bizCodeConfigList.stream()
                .map(BizCodeConfig::getMerchantId)
                .collect(Collectors.toSet());
        List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.listEnableChannelMerchId(PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name()), Lists.newArrayList(merchIdSet));

        // 1.payment -> confplus: 需要查询余额渠道，及不需要查询商户号
        List<String> noNeedSyncAccountBalanceMerchId = realChannelConfigMap.getNoNeedSyncAccountBalanceMerchId();
        if (!CollectionUtils.isEmpty(noNeedSyncAccountBalanceMerchId)) {
            merchantIdInfoList = merchantIdInfoList.stream().filter(merchantIdInfo -> !noNeedSyncAccountBalanceMerchId.contains(merchantIdInfo.getMerchantId())).collect(Collectors.toList());
        }

        merchantIdInfoList.forEach(merchantIdInfo -> {
            // payment -> paygw: 查询账户余额
            MerchPayQueryAccountBalanceGwRequest queryAccountBalanceGwRequest = new MerchPayQueryAccountBalanceGwRequest();
            MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm thirdChannelForm = buildMerchPayQueryAccountBalanceThirdChannelForm(merchPaySyncChannelAccountInfoInput, merchantIdInfo);
            queryAccountBalanceGwRequest.setThirdChannelForm(thirdChannelForm);
            MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(ThirdPartyChannel.valueOf(merchantIdInfo.getPayChannel().name()), ThirdPartyChannel.valueOf(merchantIdInfo.getPayChannel().name()), MerchPayRealChannelStepEnum.QUERY_ACCOUNT_BALANCE);
            queryAccountBalanceGwRequest.setAppId(payGwConfig.getAppId());
            queryAccountBalanceGwRequest.setInterfaceId(payGwConfig.getInterfaceId());
            MerchPayQueryAccountBalanceGwResponse merchPayQueryAccountBalanceGwResponse = merchPayPayGwClient.queryAccountBalance(queryAccountBalanceGwRequest);

            // payment -> redis: 更新指标：【账户余额信息】, key：账户余额信息_渠道_商户号 value: balance,failStartTime
            PayChannelEnum payChannelEnum = merchantIdInfo.getPayChannel();
            String merchantId = merchantIdInfo.getMerchantId();
            TransResultStatus transResultStatusEnum = merchPayQueryAccountBalanceGwResponse.getTransResultStatusEnum();
            // 账户余额查询状态
            merchPayCacheService.saveChannelAccountInfoQueryStatus(payChannelEnum, merchantId, transResultStatusEnum);
            Long accountBalance;
            if (TransResultStatus.SUCCESS.name().equals(transResultStatusEnum.name())) {
                // 查询成功
                // 账户余额
                accountBalance = merchPayQueryAccountBalanceGwResponse.getAccountBalance();
                if (!Objects.isNull(accountBalance)) {
                    merchPayCacheService.saveChannelAccountBalance(payChannelEnum, merchantId, accountBalance);
                }
            }

            // 原缓存信息
            PayChannelMerchIdInfoCacheBo channelAccountInfoCache = merchPayCacheService.getChannelAccountInfo(payChannelEnum, merchantId);
            if (Objects.isNull(channelAccountInfoCache)) {
                channelAccountInfoCache = new PayChannelMerchIdInfoCacheBo();
            }
            channelAccountInfoCache.setStatus(transResultStatusEnum);
            Date updateAt = new Date();
            channelAccountInfoCache.setUpdateAt(updateAt);

            Long accountBalanceResp = merchPayQueryAccountBalanceGwResponse.getAccountBalance();
            if (TransResultStatus.SUCCESS.name().equals(transResultStatusEnum.name())
                    && !Objects.isNull(accountBalanceResp)) {
                channelAccountInfoCache.setBalance(accountBalanceResp);
                channelAccountInfoCache.setSuccessUpdateAt(updateAt);
            }
            channelAccountInfoCache.setPayChannelEnum(payChannelEnum);
            channelAccountInfoCache.setMerchId(merchantId);
            merchPayCacheService.saveChannelAccountInfo(payChannelEnum, merchantId, channelAccountInfoCache);
        });

        return new MerchPaySyncChannelAccountInfoOutput();
    }

    @Override
    public GetPayChannelMetricsInfoOutput getPayChannelMetricsInfo(GetPayChannelMetricsInfoInput getPayChannelMetricsInfoInput) {

        MerchPayChannelAccountInfoInput merchPayChannelAccountInfoInput = MerchPayChannelAccountInfoInput.builder()
                .build();
        MerchPayChannelAccountInfoOutput allChannelAccountInfo = getAllChannelAccountInfo(merchPayChannelAccountInfoInput);
        if (Objects.isNull(allChannelAccountInfo)
                || CollectionUtils.isEmpty(allChannelAccountInfo.getMerchPayChannelAccountInfoList())) {
            return null;
        }

        List<MerchPayChannelAccountInfoOutput.AccountInfo> merchPayChannelAccountInfoList = allChannelAccountInfo.getMerchPayChannelAccountInfoList();
        // 任意数值
        List<MetricsInfo> metricsInfoGaugeList = Lists.newArrayList();
        merchPayChannelAccountInfoList.forEach(accountInfo -> {

            // 余额监控
            if (!Objects.isNull(accountInfo.getBalance())) {
                // 标签
                LinkedHashMap<String, String> balanceTags = new LinkedHashMap<>();
                balanceTags.put("payChannel", accountInfo.getPayChannel());
                balanceTags.put("merchId", accountInfo.getMerchId());
                // 状态
                balanceTags.put("queryStatus", accountInfo.getQueryStatus());

                MetricsInfo metricsBalanceInfo = MetricsInfo.builder()
                        .name(MetricsInfoNameEnum.MERCH_PAY_CHANNEL_ACCOUNT_INFO_BALANCE.getKey())
                        .tags(balanceTags)
                        .value(accountInfo.getBalance())
                        .build();
                metricsInfoGaugeList.add(metricsBalanceInfo);
            }

            // 查询状态
            // 标签
            LinkedHashMap<String, String> queryStatusTags = new LinkedHashMap<>();
            queryStatusTags.put("payChannel", accountInfo.getPayChannel());
            queryStatusTags.put("merchId", accountInfo.getMerchId());
            // 状态，失败：-1，成功：1
            MetricsInfo metricsQueryStatusInfo = MetricsInfo.builder()
                    .name(MetricsInfoNameEnum.MERCH_PAY_CHANNEL_ACCOUNT_INFO_QUERY_STATUS.getKey())
                    .tags(queryStatusTags)
                    .value(-1)
                    .build();
            if (TransResultStatus.SUCCESS.name().equals(accountInfo.getQueryStatus())) {
                metricsQueryStatusInfo.setValue(1);
            }

            metricsInfoGaugeList.add(metricsQueryStatusInfo);
        });

        return GetPayChannelMetricsInfoOutput.builder()
                .metricsInfoGaugeList(metricsInfoGaugeList)
                .build();
    }

    @Override
    public OpenAccountOutput openAccount(OpenAccountInput openAccountInput) {
        // 参数校验
        validationMerchPayOpenAccount(openAccountInput);

        // 幂等
        MerchPayTransInfo merchPayTransInfo = openAccountInput.getMerchPayTransInfo();
        String bizSerial = merchPayTransInfo.getBizSerial();
        PaymentTransInfo paymentTransInfoDb = paymentTransService.getByBizSerialTransType(bizSerial, TransType.MERCHPAY_OPEN_ACCOUNT);
        if (!Objects.isNull(paymentTransInfoDb)) {
            return OpenAccountOutput.buildPaymentTransInfo2This(paymentTransInfoDb);
        }

        // 已开户
        MerchPayUserInfo merchPayUserInfo = openAccountInput.getMerchPayUserInfo();
        String uid = merchPayUserInfo.getUid();
        ChannelInfoBo channelInfoBo = openAccountInput.getChannelInfoBo();
        ThirdPartyChannel thirdPartyChannelFullParam = channelInfoBo.getThirdPartyChannelFullParam();
        PaymentTransInfo openAccountSuccessInfo = openAccountSuccessInfo(uid, thirdPartyChannelFullParam);
        if (!Objects.isNull(openAccountSuccessInfo)) {
            return OpenAccountOutput.buildPaymentTransInfo2This(openAccountSuccessInfo);
        }

        // insert 开户申请 payment_trans
        saveOpenAccountRecord(openAccountInput);

        // 开户申请
        OpenAccountGwRequest openAccountGwRequest = new OpenAccountGwRequest();
        OpenAccountGwRequest.ThirdChannelForm thirdChannelForm = buildOpenAccountGwThirdChannelForm(openAccountInput);
        openAccountGwRequest.setThirdChannelForm(thirdChannelForm);
        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), MerchPayRealChannelStepEnum.OPEN_ACCOUNT);
        openAccountGwRequest.setAppId(payGwConfig.getAppId());
        openAccountGwRequest.setInterfaceId(payGwConfig.getInterfaceId());
        OpenAccountGwResponse openAccountGwResponse = merchPayPayGwClient.openAccount(openAccountGwRequest);

        // 开户结果更新
        if (PayUtils.isFinalStatus(openAccountGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            // 交易信息
            PaymentTransInfo updatePaymentTransInfo = buildMerchPayPayGwResponse2PaymentTransInfo(openAccountGwResponse);
            paymentTransRepository.updateByBizSerialTransTypeSelective(bizSerial, TransType.MERCHPAY_OPEN_ACCOUNT, updatePaymentTransInfo);
        }

        PaymentTransInfo paymentTransInfoApplyDb = paymentTransService.getByBizSerialTransType(bizSerial, TransType.MERCHPAY_OPEN_ACCOUNT);
        return OpenAccountOutput.buildPaymentTransInfo2This(paymentTransInfoApplyDb);
    }

    @Override
    public GetContractInfoOutput getContractInfo(GetContractInfoInput getContractInfoInput) {
        String bizCode = getContractInfoInput.getBizCode();
        PayChannelEnum payChannelEnum = getContractInfoInput.getPayChannelEnum();

        List<BizCodeConfig> bizCodeConfigList = bizCodeService.listEnabled4BizType(bizCode, BizTypeEnum.MERCH_PAY);
        BizCodeConfig bizCodeConfigYzhPay = bizCodeConfigList.stream()
                .filter(bizCodeConfig -> payChannelEnum.equals(bizCodeConfig.getPayChannel()))
                .collect(Collectors.toList())
                .get(0);

        String merchantId = bizCodeConfigYzhPay.getMerchantId();
        // 商户号配置信息
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, merchantId);

        // 协议信息参数组装
        GetContractInfoGwRequest getContractInfoGwRequest = new GetContractInfoGwRequest();
        GetContractInfoGwRequest.ThirdChannelForm thirdChannelForm = buildGetContractInfoGwThirdChannelForm(getContractInfoInput, merchantIdInfo);
        getContractInfoGwRequest.setThirdChannelForm(thirdChannelForm);
        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(ThirdPartyChannel.valueOf(payChannelEnum.name()), ThirdPartyChannel.valueOf(payChannelEnum.name()), MerchPayRealChannelStepEnum.GET_CONTRACT_INFO);
        getContractInfoGwRequest.setAppId(payGwConfig.getAppId());
        getContractInfoGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 协议信息
        GetContractInfoGwResponse getContractInfoGwResponse = merchPayPayGwClient.getContractInfo(getContractInfoGwRequest);
        GetContractInfoOutput getContractInfoOutput = GetContractInfoOutput.builder()
                .transResultStatus(getContractInfoGwResponse.getTransResultStatusEnum())
                .code(getContractInfoGwResponse.getThirdPartyCode())
                .message(getContractInfoGwResponse.getThirdPartyMessage())
                .url(getContractInfoGwResponse.getContractUrl())
                .title(getContractInfoGwResponse.getContractTitle())
                .build();

        return getContractInfoOutput;
    }

    /**
     * 获取所有渠道指标
     *
     * @param merchPayChannelAccountInfoInput
     * @return
     */
    private MerchPayChannelAccountInfoOutput getAllChannelAccountInfo(MerchPayChannelAccountInfoInput merchPayChannelAccountInfoInput) {

        // 2.payment -> DB: 代付待查询余额的商户号，biz_code_config，merchant_id_info
        String bizCode = merchPayChannelAccountInfoInput.getBizCode();
        List<BizCodeConfig> bizCodeConfigList = bizCodeService.listEnabled4BizType(bizCode, BizTypeEnum.MERCH_PAY);

        // 1.payment -> confplus: 需要查询余额渠道，及不需要查询商户号
        MerchPayConfigV2 merchPayConfigV2 = paymentConfigs.getMerchPayConfigV2();
        // payChannel-merchId
        Set<String> payChannelMerchIdSet = bizCodeConfigList.stream()
                .filter(bizCodeConfig -> {
                    PayChannelEnum payChannel = bizCodeConfig.getPayChannel();
                    MerchPayConfigV2.RealChannelConfig realChannelConfigMap = merchPayConfigV2.getRealChannelConfigMap(ThirdPartyChannel.valueOf(payChannel.name()), ThirdPartyChannel.valueOf(payChannel.name()));
                    if (Objects.isNull(realChannelConfigMap)) {
                        return false;
                    }
                    if (!realChannelConfigMap.isNeedSyncChannelAccountInfo()) {
                        // 不需要同步
                        return false;
                    }
                    List<String> noNeedSyncAccountBalanceMerchId = realChannelConfigMap.getNoNeedSyncAccountBalanceMerchId();
                    return !noNeedSyncAccountBalanceMerchId.contains(bizCodeConfig.getMerchantId());
                })
                .map(bizCodeConfig -> StringUtils.join(bizCodeConfig.getPayChannel().name(), PAYCHANNEL_MERCHID_SPILT, bizCodeConfig.getMerchantId()))
                .collect(Collectors.toSet());

        // get 余额及查询状态
        if (CollectionUtils.isEmpty(payChannelMerchIdSet)) {
            return new MerchPayChannelAccountInfoOutput();
        }

        List<MerchPayChannelAccountInfoOutput.AccountInfo> merchPayAccountInfoList = payChannelMerchIdSet.stream()
                .map(payChannelMerchId -> {
                    String[] payChannelMerchIdArray = payChannelMerchId.split(PAYCHANNEL_MERCHID_SPILT);
                    String payChannel = payChannelMerchIdArray[0];
                    String merchId = payChannelMerchIdArray[1];
                    String channelAccountInfoQueryStatus = merchPayCacheService.getChannelAccountInfoQueryStatus(PayChannelEnum.valueOf(payChannel), merchId);
                    Long channelAccountBalance = merchPayCacheService.getChannelAccountBalance(PayChannelEnum.valueOf(payChannel), merchId);
                    MerchPayChannelAccountInfoOutput.AccountInfo merchPayAccountInfo = new MerchPayChannelAccountInfoOutput.AccountInfo();
                    merchPayAccountInfo.setPayChannel(payChannel);
                    merchPayAccountInfo.setMerchId(merchId);
                    merchPayAccountInfo.setQueryStatus(channelAccountInfoQueryStatus);
                    merchPayAccountInfo.setBalance(channelAccountBalance);
                    return merchPayAccountInfo;
                })
                .collect(Collectors.toList());
        return MerchPayChannelAccountInfoOutput.builder()
                .merchPayChannelAccountInfoList(merchPayAccountInfoList)
                .build();
    }

    private BizFlowCalculateMerchPayChannelResultBo calcChannelListFromBizFlow(BizFlowCalculateMerchPayChannelBo bizFlowCalculateMerchPayChannelBo) {
        Set<PayChannelEnum> bizCodeSupportPayChannelSet = bizFlowCalculateMerchPayChannelBo.getBizCodeSupportPayChannelSet();
        if (bizCodeSupportPayChannelSet.size() > 1) {
            if (bizCodeSupportPayChannelSet.contains(PayChannelEnum.BAIDUFULLCARDPAY)) {
                // 移除 百度 渠道
                bizCodeSupportPayChannelSet.remove(PayChannelEnum.BAIDUFULLCARDPAY);

                if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_USE_BAIDUFULLCARDPAY, bizFlowCalculateMerchPayChannelBo.getUid())) {
                    // 灰度内的 uid 使用百度渠道
                    log.info("MerchPayServiceImpl calcChannelListFromBizFlow use BAIDUFULLCARDPAY uid={}", bizFlowCalculateMerchPayChannelBo.getUid());
                    return BizFlowCalculateMerchPayChannelResultBo.builder()
                            .availableMerchPayChannelSet(Sets.newHashSet(PayChannelEnum.BAIDUFULLCARDPAY))
                            .build();
                }
            }
        }

        PayChannelEnum payChannelEnum = bizCodeSupportPayChannelSet.iterator().next();
        return BizFlowCalculateMerchPayChannelResultBo.builder()
                .availableMerchPayChannelSet(Sets.newHashSet(payChannelEnum))
                .build();
    }

    @SuppressWarnings("Duplicates")
    private TransLogInfo merchPayQueryPayGwResponse2UpdateTransLog(MerchPayQueryPayGwResponse merchPayQueryPayGwResponse, JSONObject sourceExtend) {
        TransLogInfo record = new TransLogInfo();
        record.setResult(merchPayQueryPayGwResponse.getTransResultStatusEnum());
        record.setThirdPartySerial(merchPayQueryPayGwResponse.getThirdPartySerial());
        record.setMessage(merchPayQueryPayGwResponse.getThirdPartyMessage());

        String thirdPartyCode = merchPayQueryPayGwResponse.getThirdPartyCode();
        try {
            record.setCode(Integer.valueOf(thirdPartyCode));
        } catch (Exception e) {
            log.warn("userPayResultQuery respCode={} convert error", merchPayQueryPayGwResponse.getThirdPartyCode(), e);
        }

        // 扩展字段
        if (!StringUtils.isBlank(thirdPartyCode)) {
            if (Objects.isNull(sourceExtend)) {
                sourceExtend = new JSONObject();
            }
            sourceExtend.put(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE, thirdPartyCode);
            record.setExtend(sourceExtend);
        }

        // 扩展信息
        if (merchPayQueryPayGwResponse.getExtend() != null) {
            if (sourceExtend != null) {
                sourceExtend.putAll(merchPayQueryPayGwResponse.getExtend());
                record.setExtend(sourceExtend);
            } else {
                JSONObject extend = record.fetchExtend();
                extend.putAll(merchPayQueryPayGwResponse.getExtend());
                record.setExtend(sourceExtend);
            }
        }

        return record;
    }

    /**
     * 从渠道方查询交易结果
     *
     * @param transLogInfo
     * @return
     */
    private MerchPayQueryPayGwResponse queryResultFromPayChannel(TransLogInfo transLogInfo) {
        // 渠道请求参数
        MerchPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new MerchPayQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setThirdPartyMerchSerial(transLogInfo.getMerchSerial());
        thirdChannelForm.setThirdPartyMerchId(transLogInfo.getMerchId());

        MerchPayQueryPayGwRequest merchPayQueryPayGwRequest = new MerchPayQueryPayGwRequest();
        merchPayQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);
        merchPayQueryPayGwRequest.setBizTypeEnumV2(BizTypeEnumV2.MERCH_PAY_QUERY);
        merchPayQueryPayGwRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));

        // 查询交易结果从渠道方
        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = merchPayPayGwClient.merchPayQuery(merchPayQueryPayGwRequest);

        // 刷新交易状态
        refreshTransResultStatus(merchPayQueryPayGwResponse, ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()), transLogInfo.getCreatedAt());

        return merchPayQueryPayGwResponse;
    }

    /**
     * 刷新交易状态
     *
     * @param merchPayQueryPayGwResponse
     * @param thirdPartyChannel
     * @param createdAt
     */
    private void refreshTransResultStatus(MerchPayQueryPayGwResponse merchPayQueryPayGwResponse, ThirdPartyChannel thirdPartyChannel, Date createdAt) {

        MerchPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getMerchPayConfig().getThirdPartyChannelConfig(thirdPartyChannel);
        if (TransResultStatus.NOT_FOUND.equals(merchPayQueryPayGwResponse.getTransResultStatusEnum())) {
            // not found

            if (thirdPartyChannelConfig == null
                    || thirdPartyChannelConfig.getNotFoundRetryTimeIntervalMinute() <= 0) {
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
                return;
            }

            int notFoundRetryTimeIntervalMinute = thirdPartyChannelConfig.getNotFoundRetryTimeIntervalMinute();
            if (retryNotFound(createdAt, notFoundRetryTimeIntervalMinute)) {
                // unknown
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            } else {
                // failed
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            }
            return;
        }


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
     * 交易幂等
     *
     * @param bizSerial
     */
    private void transactionIdempotent(EntityTypeEnum entityTypeEnum, String bizSerial) {
        PaymentTransInfo paymentTransInfo = merchPayMulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, bizSerial, TransType.MERCH_PAY);
        if (!Objects.isNull(paymentTransInfo)) {
            throw new CjjClientException(ErrorResponseConstants.DUPLICATE_REQUEST_CODE, ErrorResponseConstants.DUPLICATE_REQUEST_MESSAGE);
        }
    }

    /**
     * 开户成功信息
     *
     * @param uid
     * @param thirdPartyChannel
     */
    private PaymentTransInfo openAccountSuccessInfo(String uid, ThirdPartyChannel thirdPartyChannel) {
        List<PaymentTransInfo> openAccountSuccessInfoList = paymentTransService.listUidTransTypeThirdPartyChannelDesc(uid, TransType.MERCHPAY_OPEN_ACCOUNT, thirdPartyChannel, TransResultStatus.SUCCESS);

        if (CollectionUtils.isEmpty(openAccountSuccessInfoList)) {
            return null;
        }
        return openAccountSuccessInfoList.get(0);
    }

    /**
     * 参数校验
     */
    private void validationMerchPayApplyInput(MerchPayApplyInput merchPayApplyInput) {

    }

    /**
     * 参数校验
     */
    private void validationMerchPayOpenAccount(OpenAccountInput openAccountInput) {

    }

    /**
     * 保存申请交易
     *
     * @param merchPayApplyInput
     */
    private void saveApply(MerchPayApplyInput merchPayApplyInput) {

        // payment_trans order_no
        String paymentTransOrderNo = paymentSequenceService.getPaymentTransSerialNo();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyInput.getMerchPayTransInfo();
        merchPayTransInfo.setPaymentTransOrderNoFullParam(paymentTransOrderNo);

        PaymentTransInfo paymentTransInfo = PaymentTransInfo.merchPayApplyInputBo2This(merchPayApplyInput);
        Date createdAt = new Date();
        paymentTransInfo.setCreatedAt(createdAt);
        merchPayTransInfo.setCreatedAtFullParam(createdAt);
        merchPayMulEntityDataShardingTableService.insert(merchPayTransInfo.getEntityTypeEnum(), paymentTransInfo);
    }

    /**
     * 落 trans_log
     *
     * @param merchPayApplyChannelInput
     * @return
     */
    private TransLogInfo insertTransLog(MerchPayApplyChannelInput merchPayApplyChannelInput) {

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial(merchPayTransInfo.getPaymentTransOrderNoFullParam());
        transLogInfo.setOrderNo(merchPayTransInfo.getPaymentTransOrderNoFullParam());
        transLogInfo.setTransType(TransType.MERCH_PAY);
        if (!StringUtils.isBlank(merchPayTransInfo.getTransactionChannelSource())) {
            transLogInfo.setTransactionChannelSource(merchPayTransInfo.getTransactionChannelSource());
        }

        Long amount = merchPayTransInfo.getAmount();
        if (amount <= Integer.MAX_VALUE) {
            transLogInfo.setAmount(amount.intValue());
        }
        transLogInfo.setLargeAmount(amount);
        transLogInfo.setBizCode(merchPayTransInfo.getBizCode());
        transLogInfo.setBizSerial(merchPayTransInfo.getBizSerial());
        transLogInfo.setResult(TransResultStatus.UNKNOWN);
        transLogInfo.setMerchDate(new Date());
        transLogInfo.setMerchSerial(merchPayTransInfo.getThirdPartyMerchSerialFullParam());

        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        transLogInfo.setMerchId(channelInfoBo.getMerchIdFullParam());
        transLogInfo.setThirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam().name());
        transLogInfo.setRealChannel(channelInfoBo.getRealChannelFullParam());

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayApplyChannelInput.getMerchPayUserInfo();
        transLogInfo.setUid(merchPayUserInfo.getUid());
        transLogInfo.setName(merchPayUserInfo.getName());
        transLogInfo.setCertificateNo(merchPayUserInfo.getCertificateNo());

        // 收款信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyChannelInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            transLogInfo.setCardNo(merchPayPayeeInfo.getPayeeCardNo());
            if (!Objects.isNull(merchPayPayeeInfo.getPayeeCardType())) {
                transLogInfo.setCardType(merchPayPayeeInfo.getPayeeCardType().name());
            }
        }

        JSONObject extend = transLogInfo.fetchExtend();
        // 付款信息
        Optional.ofNullable(merchPayApplyChannelInput.getMerchPayPayInfo()).ifPresent(e -> extend.put(ExtendKeyCode.PAY_ACCN_BR, e));
        Optional.ofNullable(merchPayTransInfo.getCollaborativeEntity()).ifPresent(e -> extend.put(ExtendKeyCode.COLLABORATIVE_ENTITY, e));
        Optional.ofNullable(merchPayTransInfo.getMerchPayWayEnumFullParam()).ifPresent(e -> extend.put(ExtendKeyCode.MERCH_PAY_WAY_ENUM, e));

        merchPayMulEntityDataShardingTableService.insertSelective(merchPayTransInfo.getEntityTypeEnum(), transLogInfo);

        merchPayTransInfo.setTransLogTransSerialFullParam(transLogInfo.getTransSerial());
        return transLogInfo;
    }

    private void doMerchPay(MerchPayApplyChannelInput merchPayApplyChannelInput, TransLogInfo transLogInfo) {

        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        String bizSerial = merchPayTransInfo.getBizSerial();
        PaymentTransInfo paymentTransInfoDB = merchPayMulEntityDataShardingTableService.getByBizSerialTransType(merchPayTransInfo.getEntityTypeEnum(), bizSerial, TransType.MERCH_PAY);
        String result = paymentTransInfoDB.getResult();
        if (!StringUtils.isBlank(result)
                && PayUtils.isFinalStatus(TransResultStatus.valueOf(result))) {
            return;
        }

        // 代付方式
        MerchPayWayEnum merchPayWayEnum = merchPayTransInfo.getMerchPayWayEnumFullParam();

        switch (merchPayWayEnum) {
            case MERGE:
                // 合并
                doMerge(merchPayApplyChannelInput, MerchPayWayEnum.MERGE, paymentTransInfoDB);
                break;
            case MERGE_PAY:
                // 合并支付
                // 1.合并打标
                doMerge(merchPayApplyChannelInput, MerchPayWayEnum.MERGE_PAY, paymentTransInfoDB);
                // 2.针对合并标进行合并出款
                doMergePay(merchPayApplyChannelInput, MerchPayWayEnum.MERGE_PAY, paymentTransInfoDB);
                break;
            case INTERCEPT:
                // 出款拦截
                doInterceptMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.INTERCEPT, paymentTransInfoDB);
                break;
            case PAYMENT:
                // 直接支付
                doPaymentMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.PAYMENT, paymentTransInfoDB, transLogInfo, MerchPayRealChannelStepEnum.APPLY);
                break;
            case CLOUD_PAYMENT:
                // 云账户代付
                doPaymentMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.CLOUD_PAYMENT, paymentTransInfoDB, transLogInfo, MerchPayRealChannelStepEnum.APPLY_CLOUD);
                break;
            case AGENT_PAYMENT:
                // 直接代发代扣
                doAgentPaymentMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.AGENT_PAYMENT, paymentTransInfoDB, transLogInfo);
                break;
            case ALIPAY:
                // 支付宝支付
                doAliPayMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.ALIPAY, paymentTransInfoDB, transLogInfo);
                break;
            case DIRECT_PAYMENT:
                // 直接支付
                doDirectPaymentMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.DIRECT_PAYMENT, paymentTransInfoDB, transLogInfo);
                break;
            case REFUND:
                // 退款
                doPaymentMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.REFUND, paymentTransInfoDB, transLogInfo, MerchPayRealChannelStepEnum.REFUND_APPLY);
                break;
            case JOINT_PAYMENT:
                // 联合代付
                doPaymentMerchPay(merchPayApplyChannelInput, MerchPayWayEnum.JOINT_PAYMENT, paymentTransInfoDB, transLogInfo, MerchPayRealChannelStepEnum.JOINT_APPLY);
                break;
            default:
                throw new CjjServerException(ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_ERROR.getCode(), ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_ERROR.getMsg());
        }
    }

    /**
     * 合并
     * PREPARE -> PREPARE_MERGE
     *
     * @param merchPayApplyChannelInput
     */
    private void doMerge(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB) {
        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        // 收款信息
        String bizCode = merchPayTransInfo.getBizCode();

        // 1.交易更新为合并出款状态
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.PREPARE_MERGE.name());
        record.setThirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam().name());
        record.setThirdPartyMerchId(channelInfoBo.getMerchIdFullParam());
        // 代付方式
        PaymentTransInfo.Extend fetchExtend = paymentTransInfoDB.fetchExtend();
        PaymentTransInfo.MerchPay merchPay = fetchExtend.getMerchPay();
        if (Objects.isNull(merchPay)) {
            merchPay = new PaymentTransInfo.MerchPay();
        }
        merchPay.setMerchPayWay(merchPayWayEnum.name());
        fetchExtend.setMerchPay(merchPay);
        record.setExtend(fetchExtend);

        // 请求参数
        String reqParam = paymentTransInfoDB.getReqParam();
        if (!StringUtils.isBlank(reqParam)) {
            MerchPayApplyInput merchPayApplyInputReqParamDB = JSONObject.parseObject(reqParam, MerchPayApplyInput.class);
            MerchPayTransInfo merchPayTransInfoDB = merchPayApplyInputReqParamDB.getMerchPayTransInfo();
            if (!Objects.isNull(merchPayTransInfoDB)) {
                // 业务模式
                merchPayTransInfoDB.setBusModFullParam(merchPayTransInfo.getBusModFullParam());
            }
            record.setReqParam(JSONObject.toJSONString(merchPayApplyInputReqParamDB));
        }

        EntityTypeEnum entityTypeEnum = merchPayTransInfo.getEntityTypeEnum();
        if (merchPayMulEntityDataShardingTableService.updatePrepareBizSerialTransTypeSelect(entityTypeEnum, merchPayTransInfo.getBizSerial(), TransType.MERCH_PAY, record) <= 0) {
            // 更新失败
            throw new CjjServerException(ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_MERGE_ERROR.getCode(), ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_MERGE_ERROR.getMsg());
        }

        // 指标统计：同 bizCode 合并付款待付款金额,单位：分
        String bizCodeSumDayFactor = buildMerchPayCacheFactor(entityTypeEnum, MerchPayWayEnum.MERGE.name().toLowerCase());
        merchPayCacheService.incrementExpireAtBizCodeAmtSumDay(bizCode, bizCodeSumDayFactor, merchPayTransInfo.getAmount(), 1);
        // 指标统计：合并付款，当前批次第一笔交易创建时间
        Date createdAt = paymentTransInfoDB.getCreatedAt();
        String crtTime = DateUtil.dateToString(createdAt, DateUtil.ALL);
        String firstTradeCreatedTimeFactor = buildMerchPayCacheFactor(entityTypeEnum, MerchPayStatisticsEnum.MERGE_PAY_FIRST_TRADE_CREATED_TIME_STATISTICS.getKey());
        merchPayCacheService.setSingleIfAbsent(bizCode, firstTradeCreatedTimeFactor, crtTime);
    }

    /**
     * 合并支付
     * 1.PREPARE -> PREPARE_MERGE
     * 2.PREPARE_MERGE 交易合并出款
     *
     * @param merchPayApplyChannelInput
     */
    private void doMergePay(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB) {

        // 1.捞当前待出款明细
        String bizCode = paymentTransInfoDB.getBizCode();
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        EntityTypeEnum entityTypeEnum = merchPayTransInfo.getEntityTypeEnum();
        List<PaymentTransInfo> paymentTransInfoList = merchPayMulEntityDataShardingTableService.listTransTypeBizCodeResultLimitAsc(
                entityTypeEnum,
                TransType.MERCH_PAY,
                bizCode,
                Lists.newArrayList(TransResultStatus.PREPARE_MERGE),
                paymentTransInfoDB.getCreatedAt(),
                mergePayConfig.getTimeIntervalLimitMinute(),
                mergePayConfig.getNumLimit()
        );
        if (CollectionUtil.isEmpty(paymentTransInfoList)) {
            return;
        }

        // redis 汇总指标缓存键
        String bizCodeSumDayFactor = buildMerchPayCacheFactor(entityTypeEnum, MerchPayWayEnum.MERGE.name().toLowerCase());
        String firstTradeCreatedTimeFactor = buildMerchPayCacheFactor(entityTypeEnum, MerchPayStatisticsEnum.MERGE_PAY_FIRST_TRADE_CREATED_TIME_STATISTICS.getKey());

        // 2.合并出款，<交易日-cardNo，交易明细>，跨日交易不能混在一起出款
        List<MerchPayMergeInput> merchPayMergeInputList = assembleMergePayInput(paymentTransInfoList, bizCode, merchPayApplyChannelInput);
        for (MerchPayMergeInput merchPayMergeInput : merchPayMergeInputList) {
            try {
                // 2.1.抢占待出款交易明细
                if (occupyPrepareMergePaymentInfo(merchPayMergeInput, entityTypeEnum)) {

                    // 更新指标
                    merchPayCacheService.deleteBizCodeAmtSumDay(bizCode, bizCodeSumDayFactor);
                    merchPayCacheService.deleteBizCodeSingleStatistics(bizCode, firstTradeCreatedTimeFactor);

                    // 2.2.出款申请
                    // 代付申请参数组装
                    MerchPayPayGwRequestV2 merchPayPayGwRequest = new MerchPayPayGwRequestV2();
                    // 请求参数填充
                    MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = buildMerchPayMergePayGwThirdChannelForm(merchPayApplyChannelInput, merchPayMergeInput);
                    merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);

                    // 渠道信息
                    ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
                    MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), MerchPayRealChannelStepEnum.APPLY_MERGE);
                    merchPayPayGwRequest.setAppId(payGwConfig.getAppId());
                    merchPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

                    // 合并出款申请
                    MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPayV2(merchPayPayGwRequest);

                }

            } catch (Exception e) {
                log.error("代付合并出款申请 执行出现异常，几分钟后重新执行, merchPayMergeInput={}", merchPayMergeInput, e);
            }
        }
    }

    /**
     * 出款拦截
     *
     * @param merchPayApplyChannelInput
     */
    private void doInterceptMerchPay(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB) {
        // 1.交易更新为出款中状态
        updatePaymentTransPrepare2Unknown(merchPayApplyChannelInput, merchPayWayEnum, paymentTransInfoDB);

        // 2.拦截条件判断
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        TransResultStatus interceptResultStatusEnumFullParam = merchPayTransInfo.getInterceptResultStatusEnumFullParam();
        if (!PayUtils.isFinalStatus(interceptResultStatusEnumFullParam)) {
            // 代付方式为拦截时必须要指明将拦截交易处理为哪种终态
            throw new CjjServerException(ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_ERROR.getCode(), ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_ERROR.getMsg());
        }

        // 3.交易拦截处理
        PayRouterResultBo payRouterResultBo = merchPayApplyChannelInput.getPayRouterResultBo();
        String transLogTransSerialFullParam = merchPayTransInfo.getTransLogTransSerialFullParam();
        TransLogInfo updateTransLogInfo = new TransLogInfo();
        updateTransLogInfo.setTransSerial(transLogTransSerialFullParam);
        updateTransLogInfo.setResult(interceptResultStatusEnumFullParam);
        try {
            updateTransLogInfo.setCode(Integer.valueOf(payRouterResultBo.getDecisionCode()));
        } catch (Exception e) {
            log.info("doInterceptMerchPay decisionCode format error decisionCode={}", payRouterResultBo.getDecisionCode(), e);
        }
        updateTransLogInfo.setMessage(payRouterResultBo.getDecisionMessage());
        updateTransLogInfo.setFinishAt(new Date());
        if (merchPayMulEntityDataShardingTableService.updateByPrimaryKeySelective(merchPayTransInfo.getEntityTypeEnum(), updateTransLogInfo, TransType.MERCH_PAY) <= 0) {
            throw new CjjServerException(ErrorRspCodeEnum.MERCH_PAY_DATA_UPDATE_ERROR.getCode(), ErrorRspCodeEnum.MERCH_PAY_DATA_UPDATE_ERROR.getMsg());
        }

        if (Objects.isNull(merchPayTransInfo.getNotifyWayEnum())) {
            // 不需要发送通知
            return;
        }
        // 4.发送通知
        SendNotifyInput sendNotifyInput = new SendNotifyInput();
        sendNotifyInput.setNotifyWayEnum(merchPayTransInfo.getNotifyWayEnum());
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, merchPayTransInfo.getBizCode(), TransType.MERCH_PAY);
        List<String> interceptNotifyUidList = transTypeBizCodeConfig.getInterceptNotifyUidList();
        sendNotifyInput.setUidList(interceptNotifyUidList);
        sendNotifyInput.setNotifyEventEnum(NotifyEventEnum.MERCH_PAY_INTERCEPT_DINGDING);
        Map<String, Object> messageData = Maps.newHashMap();
        messageData.put("bizCode", merchPayTransInfo.getBizCode());
        messageData.put("bizSerial", merchPayTransInfo.getBizSerial());
        messageData.put("uid", paymentTransInfoDB.getUid());
        sendNotifyInput.setMessageData(messageData);
        notifyService.send(sendNotifyInput);
    }

    /**
     * 支付
     *
     * @param merchPayApplyChannelInput
     */
    private void doPaymentMerchPay(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB, TransLogInfo transLogInfoDB, MerchPayRealChannelStepEnum merchPayRealChannelStepEnum) {

        // 1.交易更新为出款中状态
        updatePaymentTransPrepare2Unknown(merchPayApplyChannelInput, merchPayWayEnum, paymentTransInfoDB);

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayApplyChannelInput.getMerchPayUserInfo();
        // 代付申请前需要判断是否已开户，场景：云账户
        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        if (channelInfoBo.isNeedOpenAccountFullParam()) {
            // 需要开户，检查开户结果
            PaymentTransInfo openAccountSuccessPaymentTransInfo = openAccountSuccessInfo(merchPayUserInfo.getUid(), channelInfoBo.getThirdPartyChannelFullParam());
            if (Objects.isNull(openAccountSuccessPaymentTransInfo)) {
                // 开户失败，交易直接失败
                MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
                TransLogInfo updateTransLogInfo = buildTransLogInfoMerchPayOpenAccountFailed(merchPayTransInfo.getTransLogTransSerialFullParam());
                transLogRepository.updateByPrimaryKeySelective(updateTransLogInfo);
                return;
            }
        }

        // 2.代付申请参数组装
        MerchPayPayGwRequestV2 merchPayPayGwRequest = new MerchPayPayGwRequestV2();
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = buildMerchPayGwThirdChannelForm(merchPayApplyChannelInput);
        merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);
        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), merchPayRealChannelStepEnum);
        merchPayPayGwRequest.setAppId(payGwConfig.getAppId());
        merchPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 3.代付申请
        MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPayV2(merchPayPayGwRequest);

        // 4.同步更新代收结果信息到 trans_log
        if (PayUtils.isFinalStatus(merchPayPayGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            // 交易信息
            MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
            TransLogInfo updateTransLogInfo = buildTransLogInfoMerchPayPayGwResponse(merchPayTransInfo.getTransLogTransSerialFullParam(), merchPayPayGwResponse, transLogInfoDB);
            merchPayMulEntityDataShardingTableService.updateByPrimaryKeySelective(merchPayTransInfo.getEntityTypeEnum(), updateTransLogInfo, TransType.MERCH_PAY);

        }

    }

    /**
     * 直接代发代扣
     *
     * @param merchPayApplyChannelInput
     */
    private void doAgentPaymentMerchPay(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB, TransLogInfo transLogInfoDB) {

        // 1.交易更新为出库中状态
        updatePaymentTransPrepare2Unknown(merchPayApplyChannelInput, merchPayWayEnum, paymentTransInfoDB);

        // 2.代付申请参数组装
        MerchPayPayGwRequestV2 merchPayPayGwRequest = new MerchPayPayGwRequestV2();
        // 请求参数填充
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = buildMerchPayGwThirdChannelForm(merchPayApplyChannelInput);
        merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);
        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), MerchPayRealChannelStepEnum.APPLY_AGENT);
        merchPayPayGwRequest.setAppId(payGwConfig.getAppId());
        merchPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 3.代付申请
        MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPayV2(merchPayPayGwRequest);

        // 4.同步更新代收结果信息到 trans_log
        if (PayUtils.isFinalStatus(merchPayPayGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            // 交易信息
            MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
            TransLogInfo updateTransLogInfo = buildTransLogInfoMerchPayPayGwResponse(merchPayTransInfo.getTransLogTransSerialFullParam(), merchPayPayGwResponse, transLogInfoDB);
            transLogRepository.updateByPrimaryKeySelective(updateTransLogInfo);
        }
    }

    /**
     * 直接支付
     *
     * @param merchPayApplyChannelInput
     */
    private void doDirectPaymentMerchPay(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB, TransLogInfo transLogInfoDB) {
        // 1.交易更新为出库中状态
        updatePaymentTransPrepare2Unknown(merchPayApplyChannelInput, merchPayWayEnum, paymentTransInfoDB);

        // 2.代付申请参数组装
        MerchPayPayGwRequestV2 merchPayPayGwRequest = new MerchPayPayGwRequestV2();
        // 请求参数填充
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = buildMerchPayGwThirdChannelForm(merchPayApplyChannelInput);
        merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);
        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), MerchPayRealChannelStepEnum.APPLY_DIRECT);
        merchPayPayGwRequest.setAppId(payGwConfig.getAppId());
        merchPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 3.代付申请
        MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPayV2(merchPayPayGwRequest);

        // 4.同步更新代收结果信息到 trans_log
        if (PayUtils.isFinalStatus(merchPayPayGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
            TransLogInfo updateTransLogInfo = buildTransLogInfoMerchPayPayGwResponse(merchPayTransInfo.getTransLogTransSerialFullParam(), merchPayPayGwResponse, transLogInfoDB);
            transLogRepository.updateByPrimaryKeySelective(updateTransLogInfo);
        }
    }

    /**
     * 直接支付
     *
     * @param merchPayApplyChannelInput
     */
    private void doAliPayMerchPay(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB, TransLogInfo transLogInfoDB) {
        // 1.交易更新为出库中状态
        updatePaymentTransPrepare2Unknown(merchPayApplyChannelInput, merchPayWayEnum, paymentTransInfoDB);

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayApplyChannelInput.getMerchPayUserInfo();
        // 代付申请前需要判断是否已开户，场景：云账户
        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        if (channelInfoBo.isNeedOpenAccountFullParam()) {
            // 需要开户，检查开户结果
            PaymentTransInfo openAccountSuccessPaymentTransInfo = openAccountSuccessInfo(merchPayUserInfo.getUid(), channelInfoBo.getThirdPartyChannelFullParam());
            if (Objects.isNull(openAccountSuccessPaymentTransInfo)) {
                // 开户失败，交易直接失败
                MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
                TransLogInfo updateTransLogInfo = buildTransLogInfoMerchPayOpenAccountFailed(merchPayTransInfo.getTransLogTransSerialFullParam());
                transLogRepository.updateByPrimaryKeySelective(updateTransLogInfo);
                return;
            }
        }

        // 2.代付申请参数组装
        MerchPayPayGwRequestV2 merchPayPayGwRequest = new MerchPayPayGwRequestV2();
        // 请求参数填充
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = buildMerchPayGwThirdChannelForm(merchPayApplyChannelInput);
        merchPayPayGwRequest.setThirdChannelForm(thirdChannelForm);
        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), MerchPayRealChannelStepEnum.APPLY_ALIPAY);
        merchPayPayGwRequest.setAppId(payGwConfig.getAppId());
        merchPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 3.代付申请
        MerchPayPayGwResponse merchPayPayGwResponse = merchPayPayGwClient.merchPayV2(merchPayPayGwRequest);

        // 4.同步更新代收结果信息到 trans_log
        if (PayUtils.isFinalStatus(merchPayPayGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
            TransLogInfo updateTransLogInfo = buildTransLogInfoMerchPayPayGwResponse(merchPayTransInfo.getTransLogTransSerialFullParam(), merchPayPayGwResponse, null);
            transLogRepository.updateByPrimaryKeySelective(updateTransLogInfo);
        }
    }

    /**
     * 同步响应终态
     *
     * @param openAccountGwResponse
     */
    private PaymentTransInfo buildMerchPayPayGwResponse2PaymentTransInfo(OpenAccountGwResponse openAccountGwResponse) {
        PaymentTransInfo updatePaymentTransInfo = new PaymentTransInfo();
        updatePaymentTransInfo.setResult(openAccountGwResponse.getTransResultStatusEnum().name());
        updatePaymentTransInfo.setThirdPartySerial(openAccountGwResponse.getThirdPartySerial());
        updatePaymentTransInfo.setThirdPartyCode(openAccountGwResponse.getThirdPartyCode());
        updatePaymentTransInfo.setThirdPartyMessage(openAccountGwResponse.getThirdPartyMessage());
        return updatePaymentTransInfo;
    }

    private MerchPayPayGwRequestV2.ThirdChannelForm buildMerchPayGwThirdChannelForm(MerchPayApplyChannelInput merchPayApplyChannelInput) {
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = new MerchPayPayGwRequestV2.ThirdChannelForm();

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        MerchPayPayGwRequestV2.PayTransInfo payTransInfo = new MerchPayPayGwRequestV2.PayTransInfo();
        BeanUtils.copyProperties(merchPayTransInfo, payTransInfo);
        payTransInfo.setNotifyUrl(merchPayTransInfo.getNotifyUrlFullParam());
        payTransInfo.setNotifyMethod(merchPayTransInfo.getNotifyMethodFullParam());
        payTransInfo.setThirdPartyMerchSerial(merchPayTransInfo.getThirdPartyMerchSerialFullParam());
        payTransInfo.setPayToolEnum(merchPayTransInfo.getPayToolEnum());
        payTransInfo.setUserPayMerchSerial(merchPayTransInfo.getUserPayMerchSerial());
        payTransInfo.setRemark(merchPayTransInfo.getRemark());

        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        payTransInfo.setJointMerchPayDetailList(buildJointMerchPayDetail(merchPayTransInfo.getJointMerchPayDetailList(), channelInfoBo.getJointMerchPayConfigInfoListFullParam()));

        // 渠道信息
        MerchPayConfigV2 merchPayConfig = paymentConfigs.getMerchPayConfigV2();
        MerchPayConfigV2.RealChannelConfig realChannelConfigMap = merchPayConfig.getRealChannelConfigMap(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam());
        if (realChannelConfigMap != null) {
            payTransInfo.setNotifyUrl(realChannelConfigMap.getNotifyUrl());
            payTransInfo.setNotifyMethod(realChannelConfigMap.getNotifyMethod());
        }
        payTransInfo.setThirdPartyMerchId(channelInfoBo.getMerchIdFullParam());
        payTransInfo.setCreatedAt(merchPayTransInfo.getCreatedAtFullParam());
        // 渠道个性化信息
        BizCodeInfoConfig bizCodeInfoConfig = paymentConfigs.getBizCodeInfoConfigMap().get(merchPayTransInfo.getBizCode());
        if (!Objects.isNull(bizCodeInfoConfig)) {
            BizCodeInfoConfig.BizCodeConfig bizCodeConfig = bizCodeInfoConfig.getTransTypeBizCodeConfigMap().get(TransType.MERCH_PAY);
            Map<String, String> individualizationParamMap = bizCodeConfig.getIndividualizationParamMap();
            payTransInfo.setIndividualizationParamJson(JSON.parseObject(JSONObject.toJSONString(individualizationParamMap)));
        }
        thirdChannelForm.setPayTransInfo(payTransInfo);

        // 收款人账户信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyChannelInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            MerchPayPayGwRequestV2.PayPayeeInfo payPayeeInfo = new MerchPayPayGwRequestV2.PayPayeeInfo();
            BeanUtils.copyProperties(merchPayPayeeInfo, payPayeeInfo);
            payPayeeInfo.setThirdPartyChannelPayeeBankName(merchPayPayeeInfo.getThirdPartyChannelPayeeBankNameFullParam());
            payPayeeInfo.setThirdPartyChannelPayeeBankCode(merchPayPayeeInfo.getThirdPartyChannelPayeeBankCodeFullParam());
            thirdChannelForm.setPayPayeeInfo(payPayeeInfo);
        }

        // 付款账户信息
        MerchPayPayInfo merchPayPayInfo = merchPayApplyChannelInput.getMerchPayPayInfo();
        if (!Objects.isNull(merchPayPayInfo)) {
            MerchPayPayGwRequestV2.PayPayInfo payPayInfo = new MerchPayPayGwRequestV2.PayPayInfo();
            BeanUtils.copyProperties(merchPayPayInfo, payPayInfo);
            thirdChannelForm.setPayPayInfo(payPayInfo);
        }

        // 商户号信息
        MerchPayPayGwRequestV2.MerchInfo merchInfo = assemMerchInfo(merchPayApplyChannelInput.getChannelInfoBo());
        thirdChannelForm.setMerchInfo(merchInfo);

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayApplyChannelInput.getMerchPayUserInfo();
        MerchPayPayGwRequestV2.UserInfo userInfo = new MerchPayPayGwRequestV2.UserInfo();
        userInfo.setCertificateNo(merchPayUserInfo.getCertificateNo());
        userInfo.setCertificateType(merchPayUserInfo.getCertificateType());
        thirdChannelForm.setUserInfo(userInfo);

        return thirdChannelForm;
    }

    /**
     * 构建联合代付交易信息
     *
     * @param jointMerchPayDetailList              联合贷交易信息
     * @param jointMerchPayConfigInfoListFullParam 联合贷配置信息
     * @return 联合贷完整信息
     */
    public List<JointMerchPayDetail> buildJointMerchPayDetail(List<JointMerchPayDetail> jointMerchPayDetailList, List<JointMerchPayConfigInfo> jointMerchPayConfigInfoListFullParam) {
        if (CollectionUtils.isEmpty(jointMerchPayDetailList)
                || CollectionUtils.isEmpty(jointMerchPayConfigInfoListFullParam)) {
            return Collections.emptyList();
        }

        Map<JointMerchPayPartyCodeEnum, JointMerchPayDetail> jointMerchPayDetailMap = jointMerchPayDetailList.stream()
                .collect(Collectors.toMap(JointMerchPayDetail::getMerchPayPartyCodeEnum, Function.identity()));
        Map<JointMerchPayPartyCodeEnum, JointMerchPayConfigInfo> jointMerchPayConfigMap = jointMerchPayConfigInfoListFullParam.stream()
                .collect(Collectors.toMap(JointMerchPayConfigInfo::getMerchPayPartyCodeEnum, Function.identity()));
        jointMerchPayDetailMap.forEach((key, value) -> {
            JointMerchPayConfigInfo jointMerchPayConfigInfo = jointMerchPayConfigMap.get(key);
            if (jointMerchPayConfigInfo != null) {
                value.setMerchantId(jointMerchPayConfigInfo.getMerchantId());
            }
        });

        return new ArrayList<>(jointMerchPayDetailMap.values());
    }

    private OpenAccountGwRequest.ThirdChannelForm buildOpenAccountGwThirdChannelForm(OpenAccountInput openAccountInput) {
        OpenAccountGwRequest.ThirdChannelForm thirdChannelForm = new OpenAccountGwRequest.ThirdChannelForm();

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = openAccountInput.getMerchPayTransInfo();
        OpenAccountGwRequest.PayTransInfo payTransInfo = new OpenAccountGwRequest.PayTransInfo();
        BeanUtils.copyProperties(merchPayTransInfo, payTransInfo);
        payTransInfo.setNotifyUrl(merchPayTransInfo.getNotifyUrlFullParam());
        payTransInfo.setNotifyMethod(merchPayTransInfo.getNotifyMethodFullParam());
        payTransInfo.setThirdPartyMerchSerial(merchPayTransInfo.getThirdPartyMerchSerialFullParam());

        // 渠道信息
        ChannelInfoBo channelInfoBo = openAccountInput.getChannelInfoBo();
        payTransInfo.setThirdPartyMerchId(channelInfoBo.getMerchIdFullParam());
        payTransInfo.setCreatedAt(merchPayTransInfo.getCreatedAtFullParam());
        thirdChannelForm.setPayTransInfo(payTransInfo);

        // 收款人账户信息
        MerchPayPayeeInfo merchPayPayeeInfo = openAccountInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            OpenAccountGwRequest.PayPayeeInfo payPayeeInfo = new OpenAccountGwRequest.PayPayeeInfo();
            BeanUtils.copyProperties(merchPayPayeeInfo, payPayeeInfo);
            payPayeeInfo.setThirdPartyChannelPayeeBankName(merchPayPayeeInfo.getThirdPartyChannelPayeeBankNameFullParam());
            payPayeeInfo.setThirdPartyChannelPayeeBankCode(merchPayPayeeInfo.getThirdPartyChannelPayeeBankCodeFullParam());
            thirdChannelForm.setPayPayeeInfo(payPayeeInfo);
        }

        // 商户号信息
        OpenAccountGwRequest.MerchInfo merchInfo = assemOpenAccountMerchInfo(openAccountInput.getChannelInfoBo());
        thirdChannelForm.setMerchInfo(merchInfo);

        // 用户信息
        MerchPayUserInfo merchPayUserInfo = openAccountInput.getMerchPayUserInfo();
        OpenAccountGwRequest.UserInfo userInfo = new OpenAccountGwRequest.UserInfo();
        userInfo.setCertificateNo(merchPayUserInfo.getCertificateNo());
        userInfo.setCertificateType(merchPayUserInfo.getCertificateType());
        thirdChannelForm.setUserInfo(userInfo);

        return thirdChannelForm;
    }

    private GetContractInfoGwRequest.ThirdChannelForm buildGetContractInfoGwThirdChannelForm(GetContractInfoInput getContractInfoInput, MerchantIdInfo merchantIdInfo) {
        GetContractInfoGwRequest.ThirdChannelForm thirdChannelForm = new GetContractInfoGwRequest.ThirdChannelForm();

        // 商户号信息
        GetContractInfoGwRequest.MerchInfo merchInfo = new GetContractInfoGwRequest.MerchInfo();
        merchInfo.setMerchId(merchantIdInfo.getMerchantId());
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));
        thirdChannelForm.setMerchInfo(merchInfo);

        return thirdChannelForm;
    }

    /**
     * 同步响应终态
     *
     * @param transSerial
     * @param merchPayPayGwResponse
     */
    private TransLogInfo buildTransLogInfoMerchPayPayGwResponse(String transSerial, MerchPayPayGwResponse merchPayPayGwResponse, TransLogInfo sourceTransLogInfo) {
        TransLogInfo updateTransLogInfo = new TransLogInfo();
        updateTransLogInfo.setTransSerial(transSerial);
        updateTransLogInfo.setResult(merchPayPayGwResponse.getTransResultStatusEnum());
        updateTransLogInfo.setThirdPartySerial(merchPayPayGwResponse.getThirdPartySerial());
        try {
            updateTransLogInfo.setCode(Integer.valueOf(merchPayPayGwResponse.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("buildTransLogInfoMerchPayPayGwResponse transSerial={} code={}", transSerial, merchPayPayGwResponse.getThirdPartyCode(), e);
        }
        // 扩展字段
        String thirdPartyCode = merchPayPayGwResponse.getThirdPartyCode();
        if (!StringUtils.isBlank(thirdPartyCode)
                && !Objects.isNull(sourceTransLogInfo)) {
            JSONObject jsonObjectExtend = sourceTransLogInfo.fetchExtend();
            jsonObjectExtend.put(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_RESP_CODE, thirdPartyCode);
            updateTransLogInfo.setExtend(jsonObjectExtend);
        }
        updateTransLogInfo.setMessage(merchPayPayGwResponse.getThirdPartyMessage());
        updateTransLogInfo.setFinishAt(new Date());
        return updateTransLogInfo;
    }

    /**
     * 开户失败
     *
     * @param transSerial
     */
    private TransLogInfo buildTransLogInfoMerchPayOpenAccountFailed(String transSerial) {
        TransLogInfo updateTransLogInfo = new TransLogInfo();
        updateTransLogInfo.setTransSerial(transSerial);
        updateTransLogInfo.setResult(TransResultStatus.FAILED);
        updateTransLogInfo.setCode(ErrorRspCodeEnum.MERCH_PAY_OPEN_ACCOUNT_FAILED_ERROR.getCode());
        updateTransLogInfo.setMessage(ErrorRspCodeEnum.MERCH_PAY_OPEN_ACCOUNT_FAILED_ERROR.getMsg());
        return updateTransLogInfo;
    }

    private MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm buildMerchPayQueryAccountBalanceThirdChannelForm(MerchPaySyncChannelAccountInfoInput merchPaySyncChannelAccountInfoInput, MerchantIdInfo merchantIdInfo) {
        MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm thirdChannelForm = new MerchPayQueryAccountBalanceGwRequest.ThirdChannelForm();

        MerchPayQueryAccountBalanceGwRequest.MerchInfo mechInfo = new MerchPayQueryAccountBalanceGwRequest.MerchInfo();
        mechInfo.setMerchId(merchantIdInfo.getMerchantId());
        mechInfo.setMerchIdInfoJson(merchantIdInfo.getMerchantConfig());
        mechInfo.setExtend(merchantIdInfo.getExtend());
        thirdChannelForm.setMerchInfo(mechInfo);

        MerchPayQueryAccountBalanceGwRequest.PayPayInfo payPayInfo = new MerchPayQueryAccountBalanceGwRequest.PayPayInfo();
        thirdChannelForm.setPayPayInfo(payPayInfo);
        return thirdChannelForm;
    }

    /**
     * 合并代付
     *
     * @param merchPayApplyChannelInput
     * @param merchPayMergeInput
     * @return
     */
    private MerchPayPayGwRequestV2.ThirdChannelForm buildMerchPayMergePayGwThirdChannelForm(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayMergeInput merchPayMergeInput) {
        MerchPayPayGwRequestV2.ThirdChannelForm thirdChannelForm = new MerchPayPayGwRequestV2.ThirdChannelForm();

        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        MerchPayPayGwRequestV2.PayTransInfo payTransInfo = new MerchPayPayGwRequestV2.PayTransInfo();
        BeanUtils.copyProperties(merchPayTransInfo, payTransInfo);
        // 合并支付不支持回调, todo-gzz: error 此处需要排查下脚本中写了回调地址的渠道
        payTransInfo.setNotifyUrl(null);
        payTransInfo.setNotifyMethod(null);
        payTransInfo.setThirdPartyMerchSerial(merchPayMergeInput.getMerchSerial());
        payTransInfo.setAmount(merchPayMergeInput.getAmount());
        PayRouterResultBo payRouterResultBo = merchPayApplyChannelInput.getPayRouterResultBo();
        if (!Objects.isNull(payRouterResultBo)
                && !StringUtils.isBlank(payRouterResultBo.getDecisionMessage())) {
            // 描述信息使用策略输出的
            payTransInfo.setRemark(payRouterResultBo.getDecisionMessage());
        }

        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        payTransInfo.setThirdPartyMerchId(channelInfoBo.getMerchIdFullParam());
        payTransInfo.setCreatedAt(merchPayTransInfo.getCreatedAtFullParam());
        // 渠道个性化信息
        BizCodeInfoConfig bizCodeInfoConfig = paymentConfigs.getBizCodeInfoConfigMap().get(merchPayTransInfo.getBizCode());
        if (!Objects.isNull(bizCodeInfoConfig)) {
            BizCodeInfoConfig.BizCodeConfig bizCodeConfig = bizCodeInfoConfig.getTransTypeBizCodeConfigMap().get(TransType.MERCH_PAY);
            Map<String, String> individualizationParamMap = bizCodeConfig.getIndividualizationParamMap();
            payTransInfo.setIndividualizationParamJson(JSON.parseObject(JSONObject.toJSONString(individualizationParamMap)));
        }
        thirdChannelForm.setPayTransInfo(payTransInfo);

        // 商户号信息
        MerchPayPayGwRequestV2.MerchInfo merchInfo = assemMerchInfo(merchPayApplyChannelInput.getChannelInfoBo());
        thirdChannelForm.setMerchInfo(merchInfo);

        // 收款人账户信息--重构--by card_no
        MerchPayApplyInput merchPayApplyInput = merchPayMergeInput.getMerchPayApplyInput();
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyInput.getMerchPayPayeeInfo();
        if (!Objects.isNull(merchPayPayeeInfo)) {
            MerchPayPayGwRequestV2.PayPayeeInfo payPayeeInfo = new MerchPayPayGwRequestV2.PayPayeeInfo();
            BeanUtils.copyProperties(merchPayPayeeInfo, payPayeeInfo);
            payPayeeInfo.setThirdPartyChannelPayeeBankName(merchPayPayeeInfo.getThirdPartyChannelPayeeBankNameFullParam());
            payPayeeInfo.setThirdPartyChannelPayeeBankCode(merchPayPayeeInfo.getThirdPartyChannelPayeeBankCodeFullParam());
            thirdChannelForm.setPayPayeeInfo(payPayeeInfo);
        }
        // 刷新收款账号信息
        MerchPayPayGwRequestV2.PayPayeeInfo payPayeeInfo = refreshMergePayPayee(merchPayMergeInput.getBizCode(), merchPayMergeInput.getThirdPartyChannel());
        if (!Objects.isNull(payPayeeInfo)) {
            thirdChannelForm.setPayPayeeInfo(payPayeeInfo);
        }


        // 付款账户信息--重构
        MerchPayPayInfo merchPayPayInfo = merchPayApplyInput.getMerchPayPayInfo();
        if (!Objects.isNull(merchPayPayInfo)) {
            MerchPayPayGwRequestV2.PayPayInfo payPayInfo = new MerchPayPayGwRequestV2.PayPayInfo();
            BeanUtils.copyProperties(merchPayPayInfo, payPayInfo);
            thirdChannelForm.setPayPayInfo(payPayInfo);
        }
        // 刷新付款账号信息
        MerchPayPayGwRequestV2.PayPayInfo refreshMergePayPay = refreshMergePayPay(merchPayMergeInput.getBizCode(), merchPayMergeInput.getThirdPartyChannel());
        if (!Objects.isNull(refreshMergePayPay)) {
            thirdChannelForm.setPayPayInfo(refreshMergePayPay);
        }

        // 用户信息--重构
        MerchPayUserInfo merchPayUserInfo = merchPayApplyInput.getMerchPayUserInfo();
        MerchPayPayGwRequestV2.UserInfo userInfo = new MerchPayPayGwRequestV2.UserInfo();
        userInfo.setCertificateNo(merchPayUserInfo.getCertificateNo());
        userInfo.setCertificateType(merchPayUserInfo.getCertificateType());
        thirdChannelForm.setUserInfo(userInfo);

        return thirdChannelForm;
    }

    /**
     * 构建商户号信息
     *
     * @param channelInfoBo
     * @return
     */
    private MerchPayPayGwRequestV2.MerchInfo assemMerchInfo(ChannelInfoBo channelInfoBo) {

        MerchPayPayGwRequestV2.MerchInfo merchInfo = new MerchPayPayGwRequestV2.MerchInfo();
        merchInfo.setMerchId(channelInfoBo.getMerchIdFullParam());
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(channelInfoBo.getMerchantIdInfoFullParam()));

        return merchInfo;
    }

    /**
     * 构建商户号信息
     *
     * @param channelInfoBo
     * @return
     */
    private OpenAccountGwRequest.MerchInfo assemOpenAccountMerchInfo(ChannelInfoBo channelInfoBo) {

        OpenAccountGwRequest.MerchInfo merchInfo = new OpenAccountGwRequest.MerchInfo();
        merchInfo.setMerchId(channelInfoBo.getMerchIdFullParam());
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(channelInfoBo.getMerchantIdInfoFullParam()));

        return merchInfo;
    }

    private List<MerchPayMergeInput> assembleMergePayInput(List<PaymentTransInfo> paymentTransInfoList, String bizCode, MerchPayApplyChannelInput merchPayApplyChannelInput) {
        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        ThirdPartyChannel thirdPartyChannelFullParam = channelInfoBo.getThirdPartyChannelFullParam();

        // 合并出款，<交易日-cardNo，交易明细>，跨日交易不能混在一起出款
        Map<String, List<PaymentTransInfo>> dateCardNoPaymentTransInfoMap = paymentTransInfoList.stream()
                .map(paymentTransInfoDB -> {

                    // 刷新收款银行账号
                    String payPayeeCardNo = refreshMergePayPayeeCardNo(bizCode, thirdPartyChannelFullParam);
                    if (!StringUtils.isBlank(payPayeeCardNo)) {
                        paymentTransInfoDB.setCardNo(payPayeeCardNo);
                    }

                    return paymentTransInfoDB;
                })
                .collect(Collectors.groupingBy(paymentTransInfo -> String.join(DateUtil.dateToString(paymentTransInfo.getThirdPartyMerchDay(), null), "-", paymentTransInfo.getCardNo())));
        List<MerchPayMergeInput> merchPayMergeInputList = dateCardNoPaymentTransInfoMap.values().stream()
                .map(dateCardNoPaymentTransInfoList -> {
                    long sumAmt = dateCardNoPaymentTransInfoList.stream()
                            .mapToLong(PaymentTransInfo::getAmount)
                            .sum();
                    List<String> dateCardNoOrderNoList = dateCardNoPaymentTransInfoList.stream()
                            .map(PaymentTransInfo::getOrderNo)
                            .collect(Collectors.toList());
                    PaymentTransInfo paymentTransInfo = dateCardNoPaymentTransInfoList.get(0);

                    // 代付交易流水号
                    String merchSerial = getMerchSerial(channelInfoBo);

                    MerchPayApplyInput merchPayApplyInput = JSONObject.parseObject(paymentTransInfo.getReqParam(), MerchPayApplyInput.class);

                    MerchPayMergeInput merchPayMergeInput = MerchPayMergeInput.builder()
                            .bizCode(paymentTransInfo.getBizCode())
                            .cardNo(dateCardNoPaymentTransInfoList.get(0).getCardNo())
                            .thirdPartyChannel(thirdPartyChannelFullParam)
                            .merchSerial(merchSerial)
                            .merchId(channelInfoBo.getMerchIdFullParam())
                            .remark(merchPayTransInfo.getRemark())
                            .amount(sumAmt)
                            .paymentTransOrderNoDetailList(dateCardNoOrderNoList)
                            .merchPayApplyInput(merchPayApplyInput)
                            .build();
                    return merchPayMergeInput;
                })
                .collect(Collectors.toList());

        return merchPayMergeInputList;
    }

    /**
     * 通过状态锁定待出款的流水
     *
     * @param merchPayMergeInput 合并扣款入参信息
     * @param entityTypeEnum     主体
     *
     * @return true-锁定成功，false-锁定失败
     */
    public boolean occupyPrepareMergePaymentInfo(MerchPayMergeInput merchPayMergeInput, EntityTypeEnum entityTypeEnum) {
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.UNKNOWN.name());
        record.setThirdPartyMerchSerial(merchPayMergeInput.getMerchSerial());
        record.setThirdPartyMerchId(merchPayMergeInput.getMerchId());
        ThirdPartyChannel thirdPartyChannel = merchPayMergeInput.getThirdPartyChannel();
        record.setThirdPartyChannel(thirdPartyChannel.getChannelCode().name());

        // 刷新收款银行卡号
        String bizCode = merchPayMergeInput.getBizCode();
        String payPayeeCardNo = refreshMergePayPayeeCardNo(bizCode, thirdPartyChannel);
        if (!StringUtils.isBlank(payPayeeCardNo)) {
            record.setCardNo(payPayeeCardNo);
        }

        List<String> transOrderNo = merchPayMergeInput.getPaymentTransOrderNoDetailList();
        int updateCount = merchPayMulEntityDataShardingTableService.batchUpdatePaymentTrans(entityTypeEnum, transOrderNo, TransResultStatus.PREPARE_MERGE.name(), record);

        if (updateCount == merchPayMergeInput.getPaymentTransOrderNoDetailList().size()) {
            TransLogInfo transLog = new TransLogInfo();
            transLog.setMerchSerial(merchPayMergeInput.getMerchSerial());
            transLog.setMerchId(merchPayMergeInput.getMerchId());
            transLog.setThirdPartyChannel(thirdPartyChannel.getChannelCode().name());
            transLog.setRealChannel(thirdPartyChannel);

            // 刷新收款银行卡号
            if (!StringUtils.isBlank(payPayeeCardNo)) {
                transLog.setCardNo(payPayeeCardNo);
            }

            updateCount = merchPayMulEntityDataShardingTableService.batchUpdateTransLogs(entityTypeEnum, transOrderNo, TransResultStatus.UNKNOWN.name(), transLog);
        }

        return updateCount > 0;
    }

    private MerchPayQueryPayGwResponse doMerchPayResultQuery(TransLogInfo transLogInfoDB, MerchPayResultQueryInput merchPayResultQueryInput) {
        MerchPayWayEnum merchPayWayEnum = merchPayResultQueryInput.getMerchPayWayEnum();
        PayToolEnum payToolEnum = merchPayResultQueryInput.getPayToolEnum();
        EntityTypeEnum entityTypeEnum = merchPayResultQueryInput.getEntityTypeEnum();

        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = new MerchPayQueryPayGwResponse();
        merchPayQueryPayGwResponse.setTransResultStatusEnum(transLogInfoDB.getResult());
        switch (merchPayWayEnum) {
            case MERGE:
                // 合并出款，合并打标
            case MERGE_PAY:
                // 合并支付
                PaymentTransInfo paymentTransInfoDB = merchPayMulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, transLogInfoDB.getBizSerial(), TransType.MERCH_PAY);
                if (!TransResultStatus.UNKNOWN.name().equals(paymentTransInfoDB.getResult())) {
                    merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.valueOf(paymentTransInfoDB.getResult()));
                    return merchPayQueryPayGwResponse;
                }

                if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.MERCH_PAY_MERGEPAY_RESULT_SYNC_HIS_TRANS)) {
                    // 合并支付交易结果查询添加同批次（同 merch_serial )存在成功交易则直接将这个批次交易处理为成功，不需要再查询支付渠道
                    merchPayQueryPayGwResponse = mergePayResultSyncSameTransLog(transLogInfoDB, merchPayResultQueryInput);
                    if (PayUtils.isFinalStatus(merchPayQueryPayGwResponse.getTransResultStatusEnum())) {
                        return merchPayQueryPayGwResponse;
                    }
                }

                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.MERGE_QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case PAYMENT:
                // 直接支付
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case CLOUD_PAYMENT:
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.CLOUD_QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case AGENT_PAYMENT:
                // 直接代发代扣
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.AGENT_QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case DIRECT_PAYMENT:
                // 直接支付
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.DIRECT_QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case INTERCEPT:
                // 出款拦截
                return merchPayQueryPayGwResponse;
            case ALIPAY:
                // 支付宝代付结果查询
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.QUERY_ALIPAY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case REFUND:
                // 退款结果查询
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.REFUND_QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            case JOINT_PAYMENT:
                // 联合付款结果查询
                return queryResultFromPayChannelV2(transLogInfoDB, MerchPayRealChannelStepEnum.JOINT_QUERY, payToolEnum, merchPayWayEnum, merchPayResultQueryInput);
            default:
                return merchPayQueryPayGwResponse;
        }
    }

    /**
     * 合并支付交易结果查询添加同批次（同 merch_serial )存在成功交易则直接将这个批次交易处理为成功，不需要再查询支付渠道
     *
     * @param transLogInfoDB
     * @param merchPayResultQueryInput
     * @return
     */
    private MerchPayQueryPayGwResponse mergePayResultSyncSameTransLog(TransLogInfo transLogInfoDB, MerchPayResultQueryInput merchPayResultQueryInput) {
        ThirdPartyChannel thirdPartyChannel = EnumUtils.isValidEnum(ThirdPartyChannel.class, transLogInfoDB.getThirdPartyChannel())
                ? ThirdPartyChannel.valueOf(transLogInfoDB.getThirdPartyChannel()) : null;
        List<TransLogInfo> finalTransLogList = merchPayMulEntityDataShardingTableService.listOrderNoTransTypeDescLimit(
                merchPayResultQueryInput.getEntityTypeEnum(),
                transLogInfoDB.getMerchSerial(),
                thirdPartyChannel,
                transLogInfoDB.getTransType(),
                Lists.newArrayList(TransResultStatus.FAILED, TransResultStatus.SUCCESS),
                10);

        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = new MerchPayQueryPayGwResponse();
        merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);

        if (CollectionUtils.isEmpty(finalTransLogList)) {
            // 无终态交易继续查渠道
            return merchPayQueryPayGwResponse;
        }
        Map<TransResultStatus, List<TransLogInfo>> resultGroupTransLogMap = finalTransLogList.stream().collect(Collectors.groupingBy(TransLogInfo::getResult));
        if (resultGroupTransLogMap.size() > 1) {
            // 异常情况继续查渠道
            return merchPayQueryPayGwResponse;
        }

        TransLogInfo finalTransLog = finalTransLogList.get(0);
        TransResultStatus result = finalTransLog.getResult();
        merchPayQueryPayGwResponse.setTransResultStatusEnum(result);
        merchPayQueryPayGwResponse.setThirdPartyCode(String.valueOf(finalTransLog.getCode()));
        merchPayQueryPayGwResponse.setThirdPartyMessage(finalTransLog.getMessage());
        merchPayQueryPayGwResponse.setThirdPartySerial(finalTransLog.getThirdPartySerial());
        return merchPayQueryPayGwResponse;
    }

    /**
     * 从渠道方查询交易结果
     *
     * @param transLogInfo
     * @return
     */
    private MerchPayQueryPayGwResponse queryResultFromPayChannelV2(TransLogInfo transLogInfo, MerchPayRealChannelStepEnum merchPayRealChannelStepEnum, PayToolEnum payToolEnum, MerchPayWayEnum merchPayWayEnum, MerchPayResultQueryInput merchPayResultQueryInput) {
        if (rateLimitChannelInvoke(buildTransLogInfo2MerchPayRateLimitInput(transLogInfo, merchPayWayEnum))) {
            // 限流
            return buildRateLimitMerchPayQueryPayGwResponse();
        }

        // 1.代付申请参数组装
        MerchPayQueryPayGwRequest merchPayQueryPayGwRequest = new MerchPayQueryPayGwRequest();
        // 请求参数填充
        MerchPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new MerchPayQueryPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setThirdPartyMerchSerial(transLogInfo.getMerchSerial());
        String merchId = transLogInfo.getMerchId();
        thirdChannelForm.setThirdPartyMerchId(merchId);
        thirdChannelForm.setCreatedAt(transLogInfo.getCreatedAt());
        thirdChannelForm.setPayToolEnum(payToolEnum);
        // 商户号配置信息
        ThirdPartyChannel thirdPartyChannel = ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel());
        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name());
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, merchId);
        MerchPayQueryPayGwRequest.MerchInfo merchInfo = new MerchPayQueryPayGwRequest.MerchInfo();
        merchInfo.setMerchId(merchId);
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));
        thirdChannelForm.setMerchInfo(merchInfo);
        // 渠道个性化信息
        BizCodeInfoConfig bizCodeInfoConfig = paymentConfigs.getBizCodeInfoConfigMap().get(transLogInfo.getBizCode());
        if (!Objects.isNull(bizCodeInfoConfig)) {
            BizCodeInfoConfig.BizCodeConfig bizCodeConfig = bizCodeInfoConfig.getTransTypeBizCodeConfigMap().get(TransType.MERCH_PAY);
            Map<String, String> individualizationParamMap = bizCodeConfig.getIndividualizationParamMap();
            thirdChannelForm.setIndividualizationParamJson(JSON.parseObject(JSONObject.toJSONString(individualizationParamMap)));
        }
        if (!Objects.isNull(merchPayResultQueryInput)) {
            thirdChannelForm.setUserPayMerchSerial(merchPayResultQueryInput.getUserPayMerchSerial());
        }
        merchPayQueryPayGwRequest.setThirdChannelForm(thirdChannelForm);

        MerchPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getMerchPayConfigV2().getPayGwConfig(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()), transLogInfo.getRealChannel(), merchPayRealChannelStepEnum);
        merchPayQueryPayGwRequest.setAppId(payGwConfig.getAppId());
        merchPayQueryPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 2.查询交易结果从渠道方
        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = merchPayPayGwClient.merchPayQueryV2(merchPayQueryPayGwRequest);

        // 3.刷新交易状态
        refreshTransResultStatusV2(merchPayQueryPayGwResponse, ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()), transLogInfo.getCreatedAt());

        return merchPayQueryPayGwResponse;
    }

    private MerchPayRateLimitInput buildTransLogInfo2MerchPayRateLimitInput(TransLogInfo transLogInfo, MerchPayWayEnum merchPayWayEnum) {
        MerchPayRateLimitInput merchPayRateLimitInput = MerchPayRateLimitInput.builder()
                .bizCode(transLogInfo.getBizCode())
                .merchPayRealChannelStepEnum(MerchPayRealChannelStepEnum.QUERY)
                .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                .merchPayWay(merchPayWayEnum.name())
                .needRetry(true)
                .build();

        return merchPayRateLimitInput;
    }

    private MerchPayQueryPayGwResponse buildRateLimitMerchPayQueryPayGwResponse() {
        MerchPayQueryPayGwResponse merchPayQueryPayGwResponse = new MerchPayQueryPayGwResponse();
        merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        merchPayQueryPayGwResponse.setThirdPartyMessage("限流待重试");
        return merchPayQueryPayGwResponse;
    }

    /**
     * 刷新交易状态
     *
     * @param merchPayQueryPayGwResponse
     * @param thirdPartyChannel
     * @param createdAt
     */
    private void refreshTransResultStatusV2(MerchPayQueryPayGwResponse merchPayQueryPayGwResponse, ThirdPartyChannel thirdPartyChannel, Date createdAt) {

        MerchPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getMerchPayConfigV2().getThirdPartyChannelConfig(thirdPartyChannel);
        if (TransResultStatus.NOT_FOUND.equals(merchPayQueryPayGwResponse.getTransResultStatusEnum())) {
            // not found

            if (thirdPartyChannelConfig == null
                    || thirdPartyChannelConfig.getNotFoundRetryTimeInterval() <= 0) {
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
                return;
            }

            int notFoundRetryTimeIntervalMinute = thirdPartyChannelConfig.getNotFoundRetryTimeInterval();
            if (retryNotFound(createdAt, notFoundRetryTimeIntervalMinute)) {
                // unknown
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            } else {
                // failed
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            }
            return;
        }

        if (TransResultStatus.UNKNOWN.equals(merchPayQueryPayGwResponse.getTransResultStatusEnum())) {
            // unknown

            if (thirdPartyChannelConfig == null
                    || thirdPartyChannelConfig.getUnknownRetryTimeInterval() <= 0) {
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
                return;
            }

            int unknownRetryTimeInterval = thirdPartyChannelConfig.getUnknownRetryTimeInterval();
            if (retryUnknown(createdAt, unknownRetryTimeInterval)) {
                // unknown
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            } else {
                // failed
                merchPayQueryPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            }
            return;
        }
    }

    /**
     * biz_code 对应渠道列表
     *
     * @param merchPayTransInfo
     * @return
     */
    private List<String> getBizCodeChannelList(MerchPayTransInfo merchPayTransInfo) {
        // 交易配置信息
        TransConfigInfoBo transConfigInfoBoFullParam = merchPayTransInfo.getTransConfigInfoBoFullParam();

        List<BizCodeConfigInfoBo> bizCodeConfigInfoBoList = transConfigInfoBoFullParam.getBizCodeConfigInfoBoList();

		return bizCodeConfigInfoBoList.stream()
				.map(bizCodeConfigInfoBo -> bizCodeConfigInfoBo.getPayChannel().name())
				.distinct()
				.collect(Collectors.toList());
    }

    /**
     * 上下文参数中添加统计指标数据
     *
     * @param merchPayAssembleStrategyParamInput
     * @param paramMap
     */
    private void addStatisticsData(MerchPayAssembleStrategyParamInput merchPayAssembleStrategyParamInput, Map<String, Object> paramMap) {
        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayAssembleStrategyParamInput.getMerchPayTransInfo();
        // 收款信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayAssembleStrategyParamInput.getMerchPayPayeeInfo();
        // 用户信息
        MerchPayUserInfo merchPayUserInfo = merchPayAssembleStrategyParamInput.getMerchPayUserInfo();

        String bizCode = merchPayTransInfo.getBizCode();
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)
                || CollectionUtils.isEmpty(transTypeBizCodeConfig.getStatisticsConfigInfoList())) {
            return;
        }
        List<BizCodeInfoConfig.StatisticsConfigInfo> statisticsConfigInfoList = transTypeBizCodeConfig.getStatisticsConfigInfoList();

        // 收款账号
        String payeeCardNo = merchPayPayeeInfo.getPayeeCardNo();
        // 收款方户名
        String payeeName = merchPayPayeeInfo.getPayeeName();
        // 重复交易（同账户户名&同账号&同付款金额&同备注）
        String repeatTransKey = StringUtils.join(payeeName, ":", payeeCardNo, ":", merchPayTransInfo.getAmount(), ":", merchPayTransInfo.getRemark());
        // 同用户
        String uid = merchPayUserInfo.getUid();
        statisticsConfigInfoList.forEach(statisticsConfigInfo -> {
            MerchPayStatisticsEnum statisticsKeyEnum = statisticsConfigInfo.getStatisticsKeyEnum();
            switch (statisticsKeyEnum) {
                case UID_COUNT_STATISTICS:
                    // 同UID笔数，自然日
                    Optional<Long> bizCodeUidCountDayOpt = merchPayCacheService.getBizCodeCountDay(bizCode, uid);
                    if (bizCodeUidCountDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.UID_COUNT_STATISTICS.getKey(), bizCodeUidCountDayOpt.get());
                    }
                    break;
                case UID_AMT_SUM_STATISTICS:
                    // 同UID累计金额，自然日
                    Optional<Long> bizCodeUidAmtSumDayOpt = merchPayCacheService.getBizCodeAmtSumDay(bizCode, uid);
                    if (bizCodeUidAmtSumDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.UID_AMT_SUM_STATISTICS.getKey(), bizCodeUidAmtSumDayOpt.get());
                    }
                    break;
                case BIZ_CODE_AMT_SUM_STATISTICS:
                    // 同bizCode累计金额，自然日
                    Optional<Long> bizCodeAmtSumDayOpt = merchPayCacheService.getBizCodeAmtSumDay(bizCode, bizCode);
                    if (bizCodeAmtSumDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.BIZ_CODE_AMT_SUM_STATISTICS.getKey(), bizCodeAmtSumDayOpt.get());
                    }
                    break;
                case PAYEE_NAME_COUNT_STATISTICS:
                    // 同收款方户名笔数，自然日
                    Optional<Long> bizCodePayeeNameCountDayOpt = merchPayCacheService.getBizCodeCountDay(bizCode, payeeName);
                    if (bizCodePayeeNameCountDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.PAYEE_NAME_COUNT_STATISTICS.getKey(), bizCodePayeeNameCountDayOpt.get());
                    }
                    break;
                case REPEAT_TRANS_COUNT_STATISTICS:
                    // 重复交易（同账户户名&同账号&同付款金额&同备注）笔数，自然日
                    Optional<Long> bizCodeRepeatTransCountDayOpt = merchPayCacheService.getBizCodeCountDay(bizCode, repeatTransKey);
                    if (bizCodeRepeatTransCountDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.REPEAT_TRANS_COUNT_STATISTICS.getKey(), bizCodeRepeatTransCountDayOpt.get());
                    }
                    break;
                case PAYEE_ACCOUNT_NO_COUNT_STATISTICS:
                    // 同收款账号笔数，自然日
                    Optional<Long> bizCodePayeeCardNoCountDayOpt = merchPayCacheService.getBizCodeCountDay(bizCode, payeeCardNo);
                    if (bizCodePayeeCardNoCountDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.PAYEE_ACCOUNT_NO_COUNT_STATISTICS.getKey(), bizCodePayeeCardNoCountDayOpt.get());
                    }
                    break;
                case PAYEE_NAME_COUNT_MUL_DAY_STATISTICS:
                    // 同收款方户名累计笔数，累计自然日
                    Optional<Long> bizCodePayeeNameCountMulDayOpt = merchPayCacheService.getBizCodeCountMulDay(bizCode, payeeName);
                    if (bizCodePayeeNameCountMulDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.PAYEE_NAME_COUNT_MUL_DAY_STATISTICS.getKey(), bizCodePayeeNameCountMulDayOpt.get());
                    }
                    break;
                case REPEAT_TRANS_COUNT_MUL_DAY_STATISTICS:
                    // 重复交易（同账户户名&同账号&同付款金额&同备注）累计笔数，累计自然日
                    Optional<Long> bizCodeRepeatTransCountMulDayOpt = merchPayCacheService.getBizCodeCountMulDay(bizCode, repeatTransKey);
                    if (bizCodeRepeatTransCountMulDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.REPEAT_TRANS_COUNT_MUL_DAY_STATISTICS.getKey(), bizCodeRepeatTransCountMulDayOpt.get());
                    }
                    break;
                case PAYEE_ACCOUNT_NO_COUNT_MUL_DAY_STATISTICS:
                    // 同收款账号累计笔数，累计自然日
                    Optional<Long> bizCodePayeeCardNoCountMulDayOpt = merchPayCacheService.getBizCodeCountMulDay(bizCode, payeeCardNo);
                    if (bizCodePayeeCardNoCountMulDayOpt.isPresent()) {
                        paramMap.put(MerchPayStatisticsEnum.PAYEE_ACCOUNT_NO_COUNT_MUL_DAY_STATISTICS.getKey(), bizCodePayeeCardNoCountMulDayOpt.get());
                    }
                    break;
                case PAYMENT_REQUEST_TIME_STATISTICS:
                    // 请求时间 yyyy-MM-dd HH:mm:ss
                    paramMap.put(MerchPayStatisticsEnum.PAYMENT_REQUEST_TIME_STATISTICS.getKey(), DateUtil.getNow());
                    break;
                case MERGE_PAY_FIRST_TRADE_CREATED_TIME_STATISTICS:
                    // 合并付款，当前批次第一笔交易创建时间 yyyy-MM-dd HH:mm:ss
                    String firstTradeCreatedTimeFactor = buildMerchPayCacheFactor(merchPayTransInfo.getEntityTypeEnum(), MerchPayStatisticsEnum.MERGE_PAY_FIRST_TRADE_CREATED_TIME_STATISTICS.getKey());
                    merchPayCacheService.getSingleValue(bizCode, firstTradeCreatedTimeFactor)
                            .ifPresent(date -> paramMap.put(MerchPayStatisticsEnum.MERGE_PAY_FIRST_TRADE_CREATED_TIME_STATISTICS.getKey(), DateUtil.stringToDate(date, DateUtil.ALL)));
                    break;
                case BIZ_CODE_MERGE_AMT_SUM_STATISTICS:
                    // 同 bizCode 合并付款待付款金额,单位：分
                    String bizCodeSumDayFactor = buildMerchPayCacheFactor(merchPayTransInfo.getEntityTypeEnum(), MerchPayWayEnum.MERGE.name().toLowerCase());
                    merchPayCacheService.getBizCodeAmtSumDay(bizCode, bizCodeSumDayFactor)
                            .ifPresent(amount -> paramMap.put(MerchPayStatisticsEnum.BIZ_CODE_MERGE_AMT_SUM_STATISTICS.getKey(), amount));
                    break;
                case BIZ_CODE_INTERCEPT_AMT_SUM_STATISTICS:
                    // 同 bizCode 合并付款待付款金额,单位：分
                    merchPayCacheService.getBizCodeAmtSumDay(bizCode, MerchPayStatisticsEnum.BIZ_CODE_INTERCEPT_AMT_SUM_STATISTICS.getKey())
                            .ifPresent(amount -> paramMap.put(MerchPayStatisticsEnum.BIZ_CODE_INTERCEPT_AMT_SUM_STATISTICS.getKey(), amount));
                    break;
                default:
                    log.info("addStatisticsData not support statisticsKeyEnum={}", statisticsKeyEnum.getKey());
            }
        });
    }

    /**
     * UserPayContext 参数组装
     *
     * @param merchPayApplyInput
     * @return
     */
    private MerchPayApplyContext assembleMerchPayApplyContextParam(MerchPayApplyInput merchPayApplyInput) {

        // 完善银行卡信息
        fullBankCardInfo(merchPayApplyInput);

        MerchPayApplyContext merchPayApplyContext = MerchPayContext.mapMerchPayApplyInput2This(merchPayApplyInput);

        return merchPayApplyContext;
    }

    /**
     * 完善银行卡信息
     *
     * @param merchPayApplyInput
     * @return
     */
    public void fullBankCardInfo(MerchPayApplyInput merchPayApplyInput) {
        MerchPayTransInfo merchPayTransInfo = merchPayApplyInput.getMerchPayTransInfo();
        AccountTypeEnum accountTypeEnum = merchPayTransInfo.getAccountTypeEnum();

        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyInput.getMerchPayPayeeInfo();
        if (Objects.isNull(merchPayPayeeInfo)) {
            return;
        }

        CardBinBo cardInfo;
        if (AccountTypeEnum.TO_C.equals(accountTypeEnum)) {
            cardInfo = new CardBinBo();
            cardInfo.setCardType(merchPayPayeeInfo.getPayeeCardType().name());
            cardInfo.setBankName(merchPayPayeeInfo.getPayeeBankName());
        } else {
            if (StringUtils.isBlank(merchPayPayeeInfo.getPayeeCardNo())) {
                return;
            }
            if (!Objects.isNull(merchPayTransInfo.getPayToolEnum())
                    && !PayToolEnum.DEBIT_CARD.equals(merchPayTransInfo.getPayToolEnum())) {
                return;
            }
            if (!Objects.isNull(merchPayPayeeInfo.getPayeeAccountTypeEnum())
                    && PayeeAccountTypeEnum.EXTERNAL.equals(merchPayPayeeInfo.getPayeeAccountTypeEnum())) {
                return;
            }

            try {
                cardInfo = bankInfoService.getCardInfo(merchPayPayeeInfo.getPayeeCardNo(), merchPayPayeeInfo.getPayeeCardType(), false, false);
            } catch (Exception e) {
                log.warn("fullBankCardInfo cardInfo error", e);
                cardInfo = new CardBinBo();
            }
            if (!Objects.isNull(cardInfo) && !StringUtil.isNullOrEmpty(cardInfo.getUnipayBankCode())) {
                cardInfo.setShortBankCode(cardInfo.getUnipayBankCode().substring(0, 4));
            }
            if (!Objects.isNull(cardInfo) && !StringUtils.isBlank(cardInfo.getBankName())) {
                merchPayPayeeInfo.setPayeeBankName(cardInfo.getBankName());
            }
        }
        merchPayPayeeInfo.setCardBinBoFullParam(cardInfo);
    }

    /**
     * 交易更新为出款状态，PREPARE -> UNKNOWN
     *
     * @param merchPayApplyChannelInput
     */
    private void updatePaymentTransPrepare2Unknown(MerchPayApplyChannelInput merchPayApplyChannelInput, MerchPayWayEnum merchPayWayEnum, PaymentTransInfo paymentTransInfoDB) {
        // 渠道信息
        ChannelInfoBo channelInfoBo = merchPayApplyChannelInput.getChannelInfoBo();
        // 交易信息
        MerchPayTransInfo merchPayTransInfo = merchPayApplyChannelInput.getMerchPayTransInfo();
        // 1.交易更新为出款状态
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.UNKNOWN.name());
        record.setThirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam().name());
        record.setThirdPartyMerchSerial(merchPayTransInfo.getThirdPartyMerchSerialFullParam());
        record.setThirdPartyMerchId(channelInfoBo.getMerchIdFullParam());
        // 扩展参数
        PaymentTransInfo.Extend fetchExtend = paymentTransInfoDB.fetchExtend();
        PaymentTransInfo.MerchPay merchPay = fetchExtend.getMerchPay();
        if (Objects.isNull(merchPay)) {
            merchPay = new PaymentTransInfo.MerchPay();
        }
        merchPay.setMerchPayWay(merchPayWayEnum.name());
        fetchExtend.setMerchPay(merchPay);
        record.setExtend(fetchExtend);
        if (merchPayMulEntityDataShardingTableService.updatePrepareBizSerialTransTypeSelect(merchPayTransInfo.getEntityTypeEnum(), merchPayTransInfo.getBizSerial(), TransType.MERCH_PAY, record) <= 0) {
            // 更新失败
            throw new CjjServerException(ErrorRspCodeEnum.MERCH_PAY_DATA_UPDATE_ERROR.getCode(), ErrorRspCodeEnum.MERCH_PAY_DATA_UPDATE_ERROR.getMsg());
        }
    }

    /**
     * hb 和支付渠道交互流水号
     * 各个渠道流水号特殊点
     * 1.微信流水号长度：28，规则：只能由数字、大小写字母组成
     *
     * @param channelInfoBo
     * @return
     */
    private String getMerchSerial(ChannelInfoBo channelInfoBo) {
        IChannelService channelService = channelServiceFactory.getThirdPartyChannelOrDefault(channelInfoBo.getThirdPartyChannelFullParam());

        GetMerchSerialInput getMerchSerialInput = GetMerchSerialInput.builder()
                .thirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam())
                .realChannel(channelInfoBo.getRealChannelFullParam())
                .merchId(channelInfoBo.getMerchIdFullParam())
                .build();
        GetMerchSerialOutput getMerchSerialOutput = channelService.getMerchPayMerchSerial(getMerchSerialInput);
        return getMerchSerialOutput.getMerchSerial();
    }

    /**
     * 合并出款刷新收款账号
     * 合并付款出款时使用指定的收款账号，场景：百信还享花合并出款
     *
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    private String refreshMergePayPayeeCardNo(String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        if (Objects.isNull(mergePayConfig)) {
            return null;
        }
        if (!mergePayConfig.isNeedAppointPayPayeeInfo()) {
            // 不需要刷新收款账号
            return null;
        }

        Map<String, BizCodeInfoConfig.PayPayeeInfoConfig> channelPayPayeeInfoConfigMap = mergePayConfig.getChannelPayPayeeInfoConfigMap();
        BizCodeInfoConfig.PayPayeeInfoConfig payPayeeInfoConfig = channelPayPayeeInfoConfigMap.get(thirdPartyChannel.getChannelCode().name());
        return payPayeeInfoConfig.getPayeeCardNo();
    }

    /**
     * 合并出款刷新收款账户信息
     * <p>
     * 合并付款出款时使用指定的收款账号，场景：百信还享花合并出款
     *
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    private MerchPayPayGwRequestV2.PayPayeeInfo refreshMergePayPayee(String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        if (Objects.isNull(mergePayConfig)) {
            return null;
        }
        if (!mergePayConfig.isNeedAppointPayPayeeInfo()) {
            // 不需要刷新收款账号
            return null;
        }

        Map<String, BizCodeInfoConfig.PayPayeeInfoConfig> channelPayPayeeInfoConfigMap = mergePayConfig.getChannelPayPayeeInfoConfigMap();
        BizCodeInfoConfig.PayPayeeInfoConfig payPayeeInfoConfig = channelPayPayeeInfoConfigMap.get(thirdPartyChannel.getChannelCode().name());
        MerchPayPayGwRequestV2.PayPayeeInfo payPayeeInfo = MerchPayPayGwRequestV2.buildPayPayeeInfoConfig2PayPayeeInfo(payPayeeInfoConfig);
        return payPayeeInfo;
    }

    /**
     * 合并出款刷新收款账户信息
     * <p>
     * 合并付款出款时使用指定的收款账号，场景：百信还享花合并出款
     *
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    private MerchPayPayGwRequestV2.PayPayInfo refreshMergePayPay(String bizCode, ThirdPartyChannel thirdPartyChannel) {
        // bizConfig 配置信息
        Map<String, BizCodeInfoConfig> bizCodeInfoConfigMap = paymentConfigs.getBizCodeInfoConfigMap();
        BizCodeInfoConfig.BizCodeConfig transTypeBizCodeConfig = BizCodeInfoConfig.getTransTypeBizCodeConfig(bizCodeInfoConfigMap, bizCode, TransType.MERCH_PAY);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }
        BizCodeInfoConfig.MergePayConfig mergePayConfig = transTypeBizCodeConfig.getMergePayConfig();
        if (Objects.isNull(mergePayConfig)) {
            return null;
        }
        if (!mergePayConfig.isNeedAppointPayPayInfo()) {
            // 不需要刷新收款账号
            return null;
        }

        Map<String, BizCodeInfoConfig.PayPayInfoConfig> channelPayPayInfoConfigMap = mergePayConfig.getChannelPayPayInfoConfigMap();
        BizCodeInfoConfig.PayPayInfoConfig payPayInfoConfig = channelPayPayInfoConfigMap.get(thirdPartyChannel.getChannelCode().name());
        MerchPayPayGwRequestV2.PayPayInfo payPayInfo = MerchPayPayGwRequestV2.buildPayPayeeInfoConfig2PayInfo(payPayInfoConfig);
        return payPayInfo;
    }

    /**
     * 保存申请交易
     *
     * @param openAccountInput
     */
    private void saveOpenAccountRecord(OpenAccountInput openAccountInput) {

        PaymentTransInfo paymentTransInfo = PaymentTransInfo.merchOpenAccountInputBo2This(openAccountInput);
        // payment_trans order_no
        String paymentTransOrderNo = paymentSequenceService.getPaymentTransSerialNo();
        paymentTransInfo.setOrderNo(paymentTransOrderNo);
        paymentTransService.insert(paymentTransInfo);
    }

    /**
     * 构建缓存 key
     *
     * @param entityTypeEnum 主体
     * @param baseFactor     基础 key
     *
     * @return 缓存 key
     */
    private String buildMerchPayCacheFactor(EntityTypeEnum entityTypeEnum, String baseFactor) {
        if (entityTypeEnum == null || EntityTypeEnum.SH.equals(entityTypeEnum)) {
            return baseFactor;
        }

        return baseFactor + "_" + entityTypeEnum.name();
    }

}
