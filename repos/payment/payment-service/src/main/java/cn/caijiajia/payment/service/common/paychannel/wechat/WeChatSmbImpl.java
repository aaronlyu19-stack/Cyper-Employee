package cn.caijiajia.payment.service.common.paychannel.wechat;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayResultBo;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.innercommon.util.LitePayUtils;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.common.paychannel.ThirdAppPay;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.userpay.impl.SmbWechatPayUserPayServiceImpl;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;


/**
 * 微信苏商支付 实现
 *
 * @author yude
 */
@Service
@Slf4j
public class WeChatSmbImpl extends BaseChannelService implements ThirdAppPay {

    private static final PayLog PAY_LOG = PayLog.of(log);

    public static final String WECHAT_MERCH_SERIAL_PRE = "wechat";

    public static final String DEFAULT_CHANNEL_SOURCE = "消费";

    /**
     * 非生产环境流水号标识前缀
     */
    private static final String SIT_ENV_FLAG_PRE = "s";

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    private SmbWechatPayUserPayServiceImpl smbWechatPayUserPayServiceimpl;

    /**
     * 获取苏商微信支付参数
     *
     * @param paramsForm 参数
     * @return 微信支付参数
     */
    @Override
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {
        // 构建 PreUserPayBo
        PreUserPayBo preUserPayBo = buildPreUserPayBo(paramsForm);

        preUserPayBo.setTransDetail(null);

        // 获取支付对应的参数
        PreUserPayResultBo preUserPayResultBo = smbWechatPayUserPayServiceimpl.preApply(preUserPayBo);

        if (preUserPayResultBo == null
                || MapUtils.isEmpty(preUserPayResultBo.getAppRequestParamMap())) {
            // 获取app支付请求参数失败
            throw new CjjServerException(ErrorResponseConstants.PAYMENT_BUILD_APP_PARAM_ERROR_CODE, ErrorResponseConstants.PAYMENT_BUILD_APP_PARAM_ERROR_MSG);
        }

        return preUserPayResultBo.getAppRequestParamMap();
    }



    /**
     * 构建 PreUserPayBo
     *
     * @param thirdPayParamsForm  预支付参数
     * @return PreUserPayBo 预支付参数
     */
    public PreUserPayBo buildPreUserPayBo(ThirdPayParamsForm thirdPayParamsForm) {

        PreUserPayBo preUserPayBo = new PreUserPayBo();
        preUserPayBo.thirdPayParamsForm2PreUserPaySubmitBo(thirdPayParamsForm);
        // 支付渠道编码
        preUserPayBo.setThirdPartyChannel(ThirdPartyChannel.WEIXINSMBPAY);
        // 业务场景
        preUserPayBo.setRealChannel(ThirdPartyChannel.WEIXINSMBPAY);
        // 传给支付渠道交易流水号
        preUserPayBo.setThirdPartyMerchSerial(querySerialNo(thirdPayParamsForm.getEntityTypeEnum()));
        // 商户号
        String merchantId = queryMerchantId(thirdPayParamsForm.getBizCode(), ThirdPartyChannel.WEIXINSMBPAY);
        preUserPayBo.setThirdPartyMerchId(merchantId);
        // 请求来源
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        preUserPayBo.setRequestChannel(requestChannel);
        // 请求系统
        String os = ParameterThreadLocal.getOs();
        preUserPayBo.setOs(os);

        // 交易申请时间
        Date truncatedDate = DateUtils.truncate(new Date(), Calendar.SECOND);
        preUserPayBo.setPreUserPayApplyTime(truncatedDate);

        // 交易来源 会作为attach参数传递给第三方
        String transactionChannelSource = thirdPayParamsForm.getTransactionChannelSource();
        if(StringUtils.isBlank(transactionChannelSource)){
            transactionChannelSource = DEFAULT_CHANNEL_SOURCE;
        }
        preUserPayBo.setTransactionChannelSource(transactionChannelSource);

        // 拉取对应的配置信息
        UserPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfigV2().getThirdPartyChannelConfig(ThirdPartyChannel.WEIXINSMBPAY);
        // 描述
        preUserPayBo.setRemark(thirdPayParamsForm.getBody());
        // 订单过期时间
        int timeoutTimeInterval = thirdPartyChannelConfig.getTimeoutTimeInterval();
        preUserPayBo.setTimeoutTimeInterval(timeoutTimeInterval);

        // 分期明细
        preUserPayBo.setTransDetail(thirdPayParamsForm.getTransDetail());

        if (!StringUtils.isBlank(thirdPayParamsForm.getOpenid())) {
            preUserPayBo.setOpenid(thirdPayParamsForm.getOpenid());
        }
        preUserPayBo.setEntityTypeEnum(thirdPayParamsForm.getEntityTypeEnum());
        return preUserPayBo;
    }


    /**
     * 构建商户ID
     * <p>
     * 会请求数据库，在上线后必须配置对应的商户号
     */
    private String queryMerchantId(String bizCode, ThirdPartyChannel channel) {
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = payConfigFunctions.parseChannelForUserPay(channel)
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_CHANNEL_PARSE_FAILED, channel.name()));

        // bizCode，渠道，业务场景 --> 商户号
        return payConfigGather.merchantIdInitialize(bizCode, pairChannel.getLeft(), pairChannel.getRight())
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, pairChannel.toString()));
    }



    /**
     * 获取商户流水号
     * @param entityTypeEnum 实体类型
     * @return String 流水号
     */
    public String querySerialNo(EntityTypeEnum entityTypeEnum) {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.WECHAT_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = WECHAT_MERCH_SERIAL_PRE + DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%012d", merchSerial);
        if (!LitePayUtils.isProduction(env)) {
            serialStr = SIT_ENV_FLAG_PRE + serialStr;
        }
        return entityTypeEnum.name() + "_" + serialStr;
    }

    /**
     * 获取苏商微信支付结果
     *
     * @param paymentTrans 支付交易
     * @return 微信支付结果
     */
    @Override
    public TransResult syncPaymentTrans(PaymentTrans paymentTrans) {
        throw new UnsupportedOperationException("不支持 syncPaymentTrans");
    }


    @Override
    public Map<String, String> getPayParamsCGV2(ThirdPayParamsForm paramsForm) {
        throw new UnsupportedOperationException("不支持 getPayParamsCGV2");
    }

    @Override
    public AppPayTransResult syncTrans(TransLog transLog) {
        throw new UnsupportedOperationException("不支持 syncTrans");
    }

    @Override
    public TransResult syncMerchPayTransResult(PaymentTrans paymentTrans) {
        throw new UnsupportedOperationException("不支持 syncMerchPayTransResult");
    }

    @Override
    public TransResultStatus refund(String originBizSerial, String amount, String reason, String bizSerial, Date merchDate) {
        throw new UnsupportedOperationException("不支持 refund");
    }

    @Override
    public AppPayTransResult refundV2(String originBizSerial, String amount, String reason, String bizSerial, Date merchDate) {
        throw new UnsupportedOperationException("不支持 refundV2");
    }

    @Override
    public String buildOutTradeNoPaymentTrans(ThirdPayParamsForm form) {
        return null;
    }

    @Override
    public String buildOutTradeNoPaymentTransV2(ThirdPayParamsForm form) {
        throw new UnsupportedOperationException("不支持 buildOutTradeNoPaymentTransV2");
    }
}
