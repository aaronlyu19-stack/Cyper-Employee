package cn.caijiajia.payment.service.common;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.PaymentSwitchConfig;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.LimitSearchTransTypeApi;
import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.resp.BpmInfoResp;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.dto.BpmTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.paychannel.ThirdAppPay;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.StringUtil;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author heshuyuan
 * @date 16/3/18
 */
@Service
@Slf4j
public class PaymentTransService implements ApplicationContextAware {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    private ApplicationContext applicationContext;

    @Autowired
    private AppPayService appPayService;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private IMerchPayService merchPayService;

	@Autowired
	private IBizCodeService bizCodeService;

	@Autowired
	private PaymentSwitchConfig paymentSwitchConfig;

    @Autowired
    private MulEntityDataShardingTableService merchandiseDataShardingTableService;

    /**
     * 更新订单状态
     *
     * @param transSerial
     * @param transResult
     * @return
     */
    public int updatePaymentTransResult(String transSerial, TransResult transResult) {
        PaymentTrans record = new PaymentTrans();
        if (transResult.getCode() != null) {
            record.setThirdPartyCode(String.valueOf(transResult.getCode()));
        }
        if (null != transResult.getResult()) {
            record.setResult(transResult.getResult().toString());
        }
        if (StringUtils.isNotBlank(transResult.getMessage())) {
            record.setThirdPartyMessage(transResult.getMessage());
        }
        if(TransResultStatus.FAILED.equals(transResult.getResult()) && transResult.getHbCode() != null){
            record.setHbCode(transResult.getHbCode());
        }
        record.setOrderNo(transSerial);
        return paymentTransMapper.updateByPrimaryKeySelective(record);
    }

    @SuppressWarnings("Duplicates")
    public TransResult merchPay(MerchPayForm form) {
        if (!merchandiseDataShardingTableService.useXdDataTableApplyGray(form.getEntityTypeEnum())) {
            // XD交易，非灰度内，不使用分表
            form.setEntityTypeEnum(null);
        }

        checkAndArrangeAmount(form);

        // 获取真实的 bizCode
        form.setBizCode(getRealBizCode(form));
        form.setBizName(this.getBizName(form.getBizCode()));

        if (paymentConfigs.getCmbcPayUseOutAccount().contains(form.getBizCode())) {
            // cmbc 付款方信息外部指定关键参数校验
            checkUseOutAccount(form);
        }

        MerchPayApplyInput merchPayApplyInput = MerchPayApplyInput.mapMerchPayForm2This(form);
        MerchPayApplyOutput merchPayApplyOutput = merchPayService.apply(merchPayApplyInput);

        // 查订单表状态
        TransResultStatus transResultStatus = merchPayApplyOutput.getTransResultStatus();
        if (PayUtils.isUnknownStatus(merchPayApplyOutput.getTransResultStatus())) {
            transResultStatus = TransResultStatus.UNKNOWN;
        }
        TransResult result = TransResult.builder()
                .transSerial(merchPayApplyOutput.getPaymentTransOrderNo())
                .bizSerial(form.getBizSerial())
                .result(transResultStatus)
                .message(merchPayApplyOutput.getMessage())
                .build();
        if (!StringUtils.isBlank(merchPayApplyOutput.getPayChannelRespCode())) {
            result.setPayChannelRespCode(merchPayApplyOutput.getPayChannelRespCode());
        }
        if (!Objects.isNull(merchPayApplyOutput.getThirdPartyChannel())) {
            result.setChannels(Lists.newArrayList(merchPayApplyOutput.getThirdPartyChannel().name()));
        }
        if (!StringUtils.isBlank(merchPayApplyOutput.getThirdPartySerial())) {
            result.setThirdPartySerial(merchPayApplyOutput.getThirdPartySerial());
        }
        if (!StringUtils.isBlank(merchPayApplyOutput.getMerchSerial())) {
            result.setMerchSerial(merchPayApplyOutput.getMerchSerial());
        }
        if (PayUtils.isFinalStatus(transResultStatus)) {
            JSONObject extend = result.getExtend();
            if (Objects.isNull(extend)) {
                extend = new JSONObject();
            }
            extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, merchPayApplyOutput.getCreatedAt());
            extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, merchPayApplyOutput.getFinishedAt());
            result.setExtend(extend);
        }
        // 审批单信息
        if (!Objects.isNull(merchPayApplyOutput.getBpmTransDo())) {
            BpmTransDo bpmTransDo = merchPayApplyOutput.getBpmTransDo();
            BpmInfoResp bpmInfoResp = new BpmInfoResp();
            BeanUtils.copyProperties(bpmTransDo, bpmInfoResp);
            result.setBpmInfoResp(bpmInfoResp);
        }
        return result;
    }

    public void freshPaymentTransHbCode(PaymentTrans paymentTrans){
        if (paymentTrans != null && paymentTrans.getHbCode() == null && StringUtils.isNotBlank(paymentTrans.getResult())) {
            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.valueOf(paymentTrans.getResult()), paymentTrans.getThirdPartyMessage(), paymentTrans.getUid(), paymentTrans.getBizSerial(), paymentTrans.getThirdPartyChannel());
            paymentTrans.setHbCode(hbCode);
            if( hbCode != null && TransResultStatus.FAILED.equals(TransResultStatus.valueOf(paymentTrans.getResult()))){
                paymentTransMapper.updateByPrimaryKeySelective(paymentTrans);
            }
        }
    }

    /**
     * 更新hbcode信息
     *
     * @param entityTypeEnum 主体
     * @param paymentTrans   交易信息
     */
    public void freshPaymentTransHbCode(EntityTypeEnum entityTypeEnum, PaymentTransInfo paymentTrans){
        if (paymentTrans != null && paymentTrans.getHbCode() == null && StringUtils.isNotBlank(paymentTrans.getResult())) {
            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.valueOf(paymentTrans.getResult()), paymentTrans.getThirdPartyMessage(), paymentTrans.getUid(), paymentTrans.getBizSerial(), paymentTrans.getThirdPartyChannel());
            paymentTrans.setHbCode(hbCode);
            if( hbCode != null && TransResultStatus.FAILED.equals(TransResultStatus.valueOf(paymentTrans.getResult()))){
                TransType transType = EnumUtils.getEnum(TransType.class, paymentTrans.getTransType());
                PaymentTransInfo record = new PaymentTransInfo();
                record.setHbCode(hbCode);
                record.setOrderNo(paymentTrans.getOrderNo());
                merchandiseDataShardingTableService.updateByTransTypeBizSerialSelective(entityTypeEnum, transType, paymentTrans.getBizSerial(), record);
            }
        }
    }

    public void updatePaymentTrans(String transSerial, String message, TransResultStatus transState, Integer code) {
        PaymentTrans updPaymentTrans = new PaymentTrans();
        updPaymentTrans.setOrderNo(transSerial);
        updPaymentTrans.setResult(transState.toString());
        if (code != null) {
            updPaymentTrans.setThirdPartyCode(String.valueOf(code));
        }
        updPaymentTrans.setThirdPartyMessage(message);
        paymentTransMapper.updateByPrimaryKeySelective(updPaymentTrans);
    }

    public void updateUnknownPaymentTrans(String transSerial, String message, TransResultStatus transState, Integer code) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoEqualTo(transSerial)
                .andResultEqualTo(TransResultStatus.UNKNOWN.name());

        PaymentTrans updRecord = new PaymentTrans();
        updRecord.setResult(transState.toString());
        if (code != null) {
            updRecord.setThirdPartyCode(String.valueOf(code));
        }
        updRecord.setThirdPartyMessage(message);

        paymentTransMapper.updateByExampleSelective(updRecord, example);
    }

    public void updateUnknownPaymentTrans(String orderNo, TransResult transResult) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andResultEqualTo(TransResultStatus.UNKNOWN.name());

        PaymentTrans updRecord = new PaymentTrans();
        updRecord.setResult(transResult.getResult().toString());
        updRecord.setThirdPartyMessage(transResult.getMessage());
        if (transResult.getCode() != null) {
            updRecord.setThirdPartyCode(String.valueOf(transResult.getCode()));
        }
        if (!StringUtils.isBlank(transResult.getThirdPartySerial())) {
            // 支付渠道流水号
            updRecord.setThirdPartySerial(transResult.getThirdPartySerial());
        }

        paymentTransMapper.updateByExampleSelective(updRecord, example);
    }

    /**
     * 再请求第三方之前，更新相应的商户号、交易日期、交易流水号和渠道
     */
    public void updatePaymentTransBeforeRequest(PaymentTrans paymentTrans) {
        PaymentTrans updatePaymentTrans = new PaymentTrans();
        updatePaymentTrans.setOrderNo(paymentTrans.getOrderNo());
        updatePaymentTrans.setThirdPartyMerchId(paymentTrans.getThirdPartyMerchId());
        updatePaymentTrans.setThirdPartyMerchDay(paymentTrans.getThirdPartyMerchDay());
        updatePaymentTrans.setThirdPartyMerchSerial(paymentTrans.getThirdPartyMerchSerial());
        updatePaymentTrans.setThirdPartyChannel(paymentTrans.getThirdPartyChannel());
        updatePaymentTrans.setName(paymentTrans.getName());
        updatePaymentTrans.setCardNo(paymentTrans.getCardNo());
        updatePaymentTrans.setCardType(paymentTrans.getCardType());
        updatePaymentTrans.setExtend(paymentTrans.getExtend());

        paymentTransMapper.updateByPrimaryKeySelective(updatePaymentTrans);
    }

    /**
     * 根据bizSerial查 USER_PAY 或者 MERCH_PAY 类型交易，理论上 两种交易对应的bizSerial是唯一的，若订单表查出来两条交易则为异常数据
     *
     * @param bizSerial
     * @return
     */
    public PaymentTrans queryUserMerchPaymentTransByBizSerial(String bizSerial) {
        PaymentTransExample example = new PaymentTransExample();
        PaymentTransExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial);

        List<String> transTypes = paymentConfigs.getApiSupportSearchTransType().get(LimitSearchTransTypeApi.API_SEARCH_LOG);
        if (!CollectionUtils.isEmpty(transTypes)) {
            criteria.andTransTypeIn(transTypes);
        }

        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTrans)) {
            return null;
        }

        if (paymentTrans.size() > 1) {
            // 数据异常，一个bizSerial 对应多条订单表记录

            log.error("PaymentTransService queryUserMerchPaymentTransByBizSerial data exception bizSerial={} mapping mul payment_trans", bizSerial);
            throw new CjjServerException(ErrorResponseConstants.PAYMENT_BIZSERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_CODE, ErrorResponseConstants.PAYMENT_BIZSERIAL_MAPPING_MUL_PAYMENT_TRANS_ERROR_MSG);
        }

        return paymentTrans.get(0);
    }

    public PaymentTrans queryPaymentTransByBizSerial(String bizSerial, TransType transType) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andTransTypeEqualTo(transType.toString());

        List<PaymentTrans> paymentTrans = paymentTransMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(paymentTrans)) {
            return null;
        }
        return paymentTrans.get(0);
    }

    /**
     * 开启外部查询判断
     * @param paymentTrans
     * @return false 不做外部查询  true 开启外部查询
     */
    public boolean enableQuery(PaymentTrans paymentTrans) {
        if(paymentTrans == null || StringUtils.isBlank(paymentTrans.getThirdPartyChannel())){
            return false;
        }
        Map<String, Integer> channelQueryResultTime = paymentConfigs.getMerchPayQueryResultTime();
        //未配置的渠道，交由外部查询逻辑控制
        if(channelQueryResultTime == null || channelQueryResultTime.get(paymentTrans.getThirdPartyChannel()) == null){
            return true;
        }
        //当前时间过了设置时间，可以进入外部查询逻辑
        LocalDateTime createdAt = LocalDateTime.ofInstant(paymentTrans.getCreatedAt().toInstant(), ZoneId.systemDefault());
        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        return duration.toMinutes() > channelQueryResultTime.get(paymentTrans.getThirdPartyChannel());
    }

    public TransResult payQueryResult(PaymentTrans paymentTrans){
        if (paymentTrans == null) {
            // 需要更详细的报错信息
            return null;
        }

        if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTrans.getResult()))) {
            // 终态不需要查询
            TransResult transResult = TransResult.builder()
                    .result(TransResultStatus.valueOf(paymentTrans.getResult()))
                    .message(paymentTrans.getThirdPartyMessage())
                    .build();

            try {
                transResult.setCode(Integer.valueOf(paymentTrans.getThirdPartyCode()));
            } catch (Exception e) {
                log.info("PaymentTransService payQuery data convert error code={}", paymentTrans.getThirdPartyCode(), e);

                transResult.setCode(0);
            }

            return transResult;
        }

        if (EnumUtils.isValidEnum(ThirdAppPayEnum.class, paymentTrans.getThirdPartyChannel())) {
            // 同步 sdk 类交易结果

            ThirdAppPay thirdAppPay = appPayService.getThirdAppPay(paymentTrans.getThirdPartyChannel());
            TransResult transResult = thirdAppPay.syncMerchPayTransResult(paymentTrans);

            if (PayUtils.isFinalStatus(transResult.getResult())) {
                // 终态,更新交易结果

                // 更新订单表交易状态
                updateUnknownPaymentTrans(paymentTrans.getOrderNo(), transResult);

                // 更新trans_log 表交易状态
                transLogService.updateUnknownTransLogByOrderNo(ThirdPartyChannel.valueOf(paymentTrans.getThirdPartyChannel()), paymentTrans.getOrderNo(), transResult);
            }

            return transResult;
        }

        ThirdPartyChannel thirdPartyChannel = ThirdPartyChannel.valueOf(paymentTrans.getThirdPartyChannel());
        ThirdPartyChannelService thirdPartyChannelService =
                (ThirdPartyChannelService) applicationContext.getBean(thirdPartyChannel.getImplName());
        return thirdPartyChannelService.getPayResult(paymentTrans);
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updateUnknownTransResult(ThirdPartyChannel thirdPartyChannel, String orderNo, TransResult transResult) {
        // 更新订单表交易状态
        updateUnknownPaymentTrans(orderNo, transResult);

        // 更新trans_log 表交易状态
        transLogService.updateUnknownTransLogByOrderNo(thirdPartyChannel, orderNo, transResult);
    }

    private void checkUseOutAccount(MerchPayForm form) {
//        org.apache.http.util.Args.notBlank(form.getProduct(), "产品类型");
        org.apache.http.util.Args.notBlank(form.getPayAccnbr(), "付款方账号");
        org.apache.http.util.Args.notBlank(form.getDbtbbk(), "付方开户地区代码");
        org.apache.http.util.Args.notBlank(form.getPayeeBankAssociatedCode(), "收款行行号");
//        org.apache.http.util.Args.notBlank(form.getPayeeBankAddress(), "收方行地址");
        org.apache.http.util.Args.notBlank(form.getRemark(), "借款用途");

//        if (paymentConfigs.getCmbcPaymentParamCheck().contains(form.getBizCode())) {
//            // 3.1.支付接口参数校验
//            org.apache.http.util.Args.notBlank(form.getCrtpvc(), "支付收方省份");
//            org.apache.http.util.Args.notBlank(form.getCrtcty(), "收方城市");
//        }
    }

    @SuppressWarnings("Duplicates")
    private void checkAndArrangeAmount(MerchPayForm form) {
        Long largeAmount = form.getLargeAmount();
        Integer amount = form.getAmount();

        if (largeAmount == null && amount == null) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAY_AMOUNT_NOT_FOUND);
        }
        if (largeAmount != null && amount != null) {
            if (largeAmount.longValue() != amount.intValue()) {
                throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAY_AMOUNT_ERROR);
            } else {
                return;
            }
        }
        if (largeAmount == null) {
            form.setLargeAmount(amount.longValue());
        }
        if (amount == null && largeAmount <= Integer.MAX_VALUE) {
            form.setAmount(largeAmount.intValue());
        }
        if (form.getLargeAmount() <= 0) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAY_AMOUNT_NOT_FOUND);
        }
    }

    private String getRealBizCode(MerchPayForm form) {
        String realBizCode = form.getBizCode();
        if (!StringUtil.isNullOrEmpty(form.getProduct())) {
            Map<String, String> bizCodeProductMap = paymentConfigs.getPaymentMerchPayBizCodeProduct();
            if (bizCodeProductMap != null) {
                realBizCode = bizCodeProductMap.get(form.getBizCode() + "_" + form.getProduct());
            }
        }
        if (StringUtil.isNullOrEmpty(realBizCode)) {
            return form.getBizCode();
        }
        return realBizCode;
    }

    private String getBizName(String bizCode) {
        List<BizCodeConfig> bizCodeConfigs = bizCodeService.listBizCodeConfigListEnabledByBizCode(bizCode);
        if (CollectionUtils.isEmpty(bizCodeConfigs)) {
            return null;
        }

        return bizCodeConfigs.get(0).getBizName();
    }


    public List<PaymentTrans> selectNeedHandleAsyncRepay(int count) {

        List<PaymentTrans> paymentTrans = paymentTransMapper.selectNeedHandleAsyncRepay(count);
        if (CollectionUtils.isEmpty(paymentTrans)) {
            return Lists.newArrayList();
        }

        return paymentTrans;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

}
