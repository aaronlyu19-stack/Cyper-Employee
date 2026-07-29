package cn.caijiajia.payment.service.common.paychannel.wechat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.WeChatConfig;
import cn.caijiajia.payment.common.configuration.entity.WeChatPayLimitConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.*;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.InterfaceVersionConstant;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatCreateOrderParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatCreateOrderResponse;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatInvokePayParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatJSAPIInvokePayParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatOrderQueryParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatOrderQueryResponse;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatOrderQueryResult;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatRefundParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatRefundQueryParam;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatRefundQueryResponse;
import cn.caijiajia.payment.domain.bo.common.wechat.WeChatRefundResponse;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayResultBo;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.innercommon.util.LitePayUtils;
import cn.caijiajia.payment.innercommon.util.bo.LiteLogPayLoad;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogDetail;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.dto.TransLogExtend;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.TransLogExtendMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.TransLogDetailService;
import cn.caijiajia.payment.service.common.channel.BaseChannelService;
import cn.caijiajia.payment.service.common.datamanage.FetchDataService;
import cn.caijiajia.payment.service.common.paychannel.ThirdAppPay;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.RandomUtil;
import cn.caijiajia.payment.util.SignUtil;
import cn.caijiajia.payment.util.XmlUtil;
import cn.caijiajia.payment.util.httpclientadapter.path.PayChannelPathUtils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.thoughtworks.xstream.XStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * Created by qmac on 17/4/7.
 */
@Service
@Slf4j
public class WeChatImpl extends BaseChannelService implements ThirdAppPay {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String WE_CHAT_COMMON_CONFIG = "COMMON_CONFIG";
    private static final String WE_CHAT_TRANS_FAILED_MESSAGE = "交易失败";
    private static final String WE_CHAT_ORDER_SUCCESS = "SUCCESS";
    private static final String WE_CHAT_ORDER_REFUND = "REFUND";
    private static final String WE_CHAT_ORDER_FAIL = "FAIL";
    /**
     * 非生产环境流水号标识前缀
     */
    private static final String SIT_ENV_FLAG_PRE = "s";

    @Value("${wechatpay.callBackNotify.url}")
    private String callBackNotifyUrl;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogExtendMapper transLogExtendMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private TransLogDetailService transLogDetailService;

    @Autowired
    private WechatService wechatService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private FetchDataService fetchDataService;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    @Autowired
    private IUserPayService weiXinPayUserPayServiceImpl;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    private static final int NONCE_STR_LENGTH = 16;

    private static final String SEQUENCE_WECHAT_PAY_PREFIX = "WeChat";

    private static final String SEQUENCE_WECHAT_PAY_KEY = "WeChat";

    private static final String SEQUENCE_WECHAT_REFUND_PREFIX = "WeChat-Refund";

    private static final String SEQUENCE_WECHAT_REFUND_KEY = "WeChat-Refund";

    private static final String PATTERN = "yyyyMMddHHmmss";

    private static final ImmutableMap<Class<?>, XStream> IMMUTABLE_XSTREAM_MAP;

    // merch_serial 流水号前缀
    public static final String WECHAT_MERCH_SERIAL_PRE = "wechat";

    /**
     * 微信交易类型：JSAPI（微信小程序）
     */
    private static final String WECHAT_TRADE_TYPE_JSAPI = "JSAPI";

    static {
        @SuppressWarnings("unchecked") ArrayList<Class<?>> xStreamClasses = Lists.newArrayList(WeChatCreateOrderParam.class,
                WeChatRefundParam.class, WeChatRefundQueryParam.class, WeChatOrderQueryParam.class);

        Map<Class<?>, XStream> xStreamMap = new HashMap<>();
        for (Class<?> xStreamClass : xStreamClasses) {
            xStreamMap.put(xStreamClass, XmlUtil.buildWeChatRequestXml(xStreamClass));
        }

        @SuppressWarnings("unchecked") List<Class<?>> xStreamClasses2 = Lists.newArrayList(WeChatCreateOrderResponse.class, WeChatRefundResponse.class,
                WeChatRefundQueryResponse.class, WeChatOrderQueryResponse.class);
        for (Class<?> aClass : xStreamClasses2) {
            xStreamMap.put(aClass, XmlUtil.genObjectFromXML(aClass));
        }

        IMMUTABLE_XSTREAM_MAP = ImmutableMap.copyOf(xStreamMap);
    }

    @Override
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {

        if (appParamV3(paramsForm.getInterfaceVersion())) {
            // v3接口
            Map<String, String> userPayAppParam = getUserPayAppParam(paramsForm);
            return userPayAppParam;
        }

        try {
            Map<String, String> resultMap = Maps.newHashMap();
            String bizCode = paramsForm.getBizCode();
            WeChatConfig weChatConfig = getWeChatConfigByRc(ParameterThreadLocal.getRequestChannel(), bizCode);
            WeChatCreateOrderParam weChatCreateOrderParam = buildCreateOrderRequest(paramsForm, weChatConfig);
            String requestXml = toXML(weChatCreateOrderParam);
            PAY_LOG.info("获取微信支付参数实际请求 xml：" + requestXml.replaceAll("\n", ""));
            String responseXml = doPostXmlUtf8(PayChannelPathUtils.weChatPayCreateOrder(), requestXml);
            PAY_LOG.info("获取微信支付参数实际响应 xml：" + responseXml.replaceAll("\n", ""));

            WeChatCreateOrderResponse weChatCreateOrderResponse = fromXML(WeChatCreateOrderResponse.class, responseXml);
            if ("SUCCESS".equals(weChatCreateOrderResponse.getReturnCode())) {
                if (!SignUtil.checkSign(responseXml, weChatConfig.getKey())) {
                    throw new CjjClientException(ErrorResponseConstants.VERIFY_SIGN_ERR_CODE,
                        ErrorResponseConstants.VERIFY_SIGN_ERR_MSG);
                }

                if (WECHAT_TRADE_TYPE_JSAPI.equals(weChatCreateOrderResponse.getTradeType())) {
                    WeChatJSAPIInvokePayParam weChatJSAPIInvokePayParam = buildJSAPIInvokePayParam(weChatCreateOrderResponse, weChatConfig);
                    resultMap = buildJSAPIResultMap(weChatJSAPIInvokePayParam, weChatCreateOrderResponse);
                } else {
                    WeChatInvokePayParam weChatInvokePayParam = buildInvokePayParam(weChatCreateOrderResponse, weChatConfig);
                    resultMap = buildResultMap(weChatInvokePayParam);
                }

            }

            return resultMap;
        } catch (Exception e) {
            PAY_LOG.error(e, "获取微信支付参数出现异常：" + JSON.toJSONString(paramsForm));
            throw new CjjClientException(ErrorResponseConstants.CREATE_UNIFIED_ORDER_ERROR_CODE,
                ErrorResponseConstants.CREATE_UNIFIED_ORDER_ERROR_MSG, e);
        }
    }

    @Override
    public Map<String, String> getPayParamsCGV2(ThirdPayParamsForm paramsForm) {
        // 唤醒sdk需要的参数
        Map<String, String> payParams = getPayParams(paramsForm);

        // 增加 payment 需要返回给上游的业务参数
        JSONObject extend = new JSONObject();
        extend.put("bizSerial", paramsForm.getBizSerial());
        payParams.put("extend", extend.toJSONString());

        return payParams;
    }

    private String toXML(Object object) {
        XStream xStream = IMMUTABLE_XSTREAM_MAP.get(object.getClass());
        Preconditions.checkNotNull(xStream, String.format("XStream 对象找不到 %s", object.getClass().toString()));
        return xStream.toXML(object);
    }

    private <T> T fromXML(Class<T> responseClass, String xml) {
        XStream xStream = IMMUTABLE_XSTREAM_MAP.get(responseClass);
        Preconditions.checkNotNull(xStream, String.format("XStream 对象找不到 %s", responseClass.toString()));
        //noinspection unchecked
        return (T) xStream.fromXML(xml);
    }

    @Override
    public AppPayTransResult syncTrans(TransLog transLog) {
        if (BizCodeEnum.WECHAT_PAY_REFUND.toString().equals(transLog.getBizCode())) {
            throw new CjjClientException(1001, "错误调用微信退款查询结果接口");
        }

        AppPayTransResult transResult = new AppPayTransResult();
        WeChatOrderQueryResult orderResult = queryPayOrderResult(transLog.getBizSerial(), transLog.getBizCode());
        TransResultStatus resultStatus = orderResult.getResultStatus();

        // UNKNOWN状态超过一定时间，直接置失败
        if (TransResultStatus.UNKNOWN.equals(resultStatus)) {
            WeChatPayLimitConfig weChatPayLimitConfig = paymentConfigs.getWeChatPayLimitConfig();
            if (weChatPayLimitConfig != null) {
                DateTime expiredTime = new DateTime().plusHours(-weChatPayLimitConfig.getUnknownOrderExpiredHour());
                if (new DateTime(transLog.getCreatedAt()).isBefore(expiredTime)) {
                    resultStatus = TransResultStatus.FAILED;
                    orderResult.setMessage(WE_CHAT_TRANS_FAILED_MESSAGE);
                }
            }
        }

        transResult.setWeChatOpenId(orderResult.getOpenId());
        transResult.setMessage(orderResult.getMessage());
        transResult.setTransResultStatus(resultStatus);
        return transResult;
    }

    @Override
    public TransResult syncPaymentTrans(PaymentTrans paymentTrans) {
        TransResult transResult = new TransResult();

        WeChatOrderQueryResult orderResult = queryPayOrderResultPaymentTrans(paymentTrans.getOrderNo(), paymentTrans.getThirdPartyMerchSerial(), paymentTrans.getBizCode());
        TransResultStatus resultStatus = orderResult.getResultStatus();

        // UNKNOWN状态超过一定时间，直接置失败
        if (TransResultStatus.UNKNOWN.equals(resultStatus)) {
            WeChatPayLimitConfig weChatPayLimitConfig = paymentConfigs.getWeChatPayLimitConfig();
            if (weChatPayLimitConfig != null) {
                DateTime expiredTime = new DateTime().plusHours(-weChatPayLimitConfig.getUnknownOrderExpiredHour());
                if (new DateTime(paymentTrans.getCreatedAt()).isBefore(expiredTime)) {
                    resultStatus = TransResultStatus.FAILED;
                    orderResult.setMessage(WE_CHAT_TRANS_FAILED_MESSAGE);
                }
            }
        }

        transResult.setMessage(orderResult.getMessage());
        transResult.setResult(resultStatus);
        transResult.setThirdPartySerial(orderResult.getOutTradeNo());
        return transResult;
    }

    @Override
    public TransResult syncMerchPayTransResult(PaymentTrans paymentTrans) {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        BeanUtils.copyProperties(paymentTrans, paymentTransInfo);

        TransResult transResult = wechatService.getPayResultPaymentTrans(paymentTransInfo);

        return transResult;
    }

    @Override
    public TransResultStatus refund(String originBizSerial, String amount, String reason, String bizSerial, Date merchDate) {
        return null;
    }

    @Override
    public AppPayTransResult refundV2(String originBizSerial, String amount, String reason, String bizSerial, Date merchDate) {
        return null;
    }

    /**
     * 查询微信支付结果
     */
    public WeChatOrderQueryResult queryPayOrderResult(String bizSerial, String bizCode) {
        WeChatOrderQueryResult orderQueryResult = WeChatOrderQueryResult.builder().build();
        orderQueryResult.setResultStatus(TransResultStatus.UNKNOWN);
        try {
            WeChatConfig weChatConfig = getWeChatConfigByBizSerial(bizSerial, bizCode);
            WeChatOrderQueryParam weChatOrderQueryParam = buildOrderQueryRequest(bizSerial, weChatConfig);
            String requestXml = toXML(weChatOrderQueryParam);
            PAY_LOG.info("查询微信订单参数请求：" + requestXml.replaceAll("\n", "") + " ,bizSerial: " + bizSerial);
            String responseXml = doPostXmlUtf8(PayChannelPathUtils.weChatPayOrderQuery(), requestXml);
            PAY_LOG.info("查询微信订单参数响应：" + responseXml.replaceAll("\n", "") + " ,bizSerial: " + bizSerial);

            WeChatOrderQueryResponse orderQueryResponse = fromXML(WeChatOrderQueryResponse.class, responseXml);
            PAY_LOG.info("查询微信订单参数响应「已解码」：" + JSON.toJSONString(orderQueryResponse) + " ,bizSerial: " + bizSerial);

            //1. 先验证return_code和交易流水
            if (!TransResultStatus.SUCCESS.toString().equals(orderQueryResponse.getReturnCode())
                && !bizSerial.equals(orderQueryResponse.getOutTradeNo())) {
                throw new CjjClientException(ErrorResponseConstants.WECHAT_ORDER_QUERY_NET_ERROR_CODE, ErrorResponseConstants.WECHAT_ORDER_QUERY_NET_ERROR_MSG);
            }
            //2. 验签
            if (!SignUtil.checkSign(responseXml, weChatConfig.getKey())) {
                throw new CjjClientException(ErrorResponseConstants.VERIFY_SIGN_ERR_CODE, ErrorResponseConstants.VERIFY_SIGN_ERR_MSG);
            }
            //3. 验证result_code和trade_state
            convertOrderResult(orderQueryResult, orderQueryResponse);
            orderQueryResult.setOutTradeNo(orderQueryResponse.getOutTradeNo());
        } catch (Exception e) {
            PAY_LOG.error(e, " 查询微信订单异常. bizSerial: " + bizSerial);
            throw new CjjClientException(ErrorResponseConstants.WECHAT_ORDER_QUERY_ERROR_CODE, ErrorResponseConstants.WECHAT_ORDER_QUERY_ERROR_MSG);
        }
        return orderQueryResult;
    }

    /**
     * 查询微信支付结果
     */
    public WeChatOrderQueryResult queryPayOrderResultPaymentTrans(String orderNo, String merchSerial, String bizCode) {
        WeChatOrderQueryResult orderQueryResult = WeChatOrderQueryResult.builder().build();
        orderQueryResult.setResultStatus(TransResultStatus.UNKNOWN);
        try {
            WeChatConfig weChatConfig = getWeChatConfigByBizSerial(orderNo, bizCode);
            WeChatOrderQueryParam weChatOrderQueryParam = buildOrderQueryRequest(merchSerial, weChatConfig);
            String requestXml = toXML(weChatOrderQueryParam);
            PAY_LOG.info("查询微信订单参数请求：" + requestXml.replaceAll("\n", "") + " ,merchSerial: " + merchSerial);
            String responseXml = doPostXmlUtf8(PayChannelPathUtils.weChatPayOrderQuery(), requestXml);
            PAY_LOG.info("查询微信订单参数响应：" + responseXml.replaceAll("\n", "") + " ,merchSerial: " + merchSerial);

            WeChatOrderQueryResponse orderQueryResponse = fromXML(WeChatOrderQueryResponse.class, responseXml);
            PAY_LOG.info("查询微信订单参数响应「已解码」：" + JSON.toJSONString(orderQueryResponse) + " ,merchSerial: " + merchSerial);

            //1. 先验证return_code和交易流水
            if (!TransResultStatus.SUCCESS.toString().equals(orderQueryResponse.getReturnCode())
                    && !merchSerial.equals(orderQueryResponse.getOutTradeNo())) {
                throw new CjjClientException(ErrorResponseConstants.WECHAT_ORDER_QUERY_NET_ERROR_CODE, ErrorResponseConstants.WECHAT_ORDER_QUERY_NET_ERROR_MSG);
            }
            //2. 验签
            if (!SignUtil.checkSign(responseXml, weChatConfig.getKey())) {
                throw new CjjClientException(ErrorResponseConstants.VERIFY_SIGN_ERR_CODE, ErrorResponseConstants.VERIFY_SIGN_ERR_MSG);
            }
            //3. 验证result_code和trade_state
            convertOrderResult(orderQueryResult, orderQueryResponse);
            orderQueryResult.setOutTradeNo(orderQueryResponse.getWechatOrderNo());
        } catch (Exception e) {
            PAY_LOG.error(e, " 查询微信订单异常. merchSerial: " + merchSerial);
            throw new CjjClientException(ErrorResponseConstants.WECHAT_ORDER_QUERY_ERROR_CODE, ErrorResponseConstants.WECHAT_ORDER_QUERY_ERROR_MSG);
        }
        return orderQueryResult;
    }

    private void convertOrderResult(WeChatOrderQueryResult orderQueryResult, WeChatOrderQueryResponse orderQueryResponse) {
        String resultCode = orderQueryResponse.getResultCode();
        String tradeState = orderQueryResponse.getTradeState();
        String message = orderQueryResponse.getErrCodeDes() + "|" + orderQueryResponse.getTradeStateDesc();

        orderQueryResult.setOpenId(orderQueryResponse.getOpenId());
        if (WE_CHAT_ORDER_FAIL.equals(resultCode)) {
            orderQueryResult.setMessage(message);
            orderQueryResult.setResultStatus(TransResultStatus.FAILED);
        }

        if (WE_CHAT_ORDER_SUCCESS.equals(resultCode)) {
            if (WE_CHAT_ORDER_SUCCESS.equals(tradeState) || WE_CHAT_ORDER_REFUND.equals(tradeState)) {
                orderQueryResult.setResultStatus(TransResultStatus.SUCCESS);
                return;
            }

            WeChatPayLimitConfig limitConfig = paymentConfigs.getWeChatPayLimitConfig();
            if (limitConfig != null && limitConfig.getOrderFailedCodes() != null && limitConfig.getOrderFailedCodes().contains(tradeState)) {
                orderQueryResult.setMessage(message);
                orderQueryResult.setResultStatus(TransResultStatus.FAILED);
            } else {
                orderQueryResult.setResultStatus(TransResultStatus.UNKNOWN);
            }
        }
    }

    @Override
    @SuppressWarnings("Duplicates")
    public String buildOutTradeNoPaymentTrans(ThirdPayParamsForm form) {
        if (appParamV3(form.getInterfaceVersion())) {
            // v3接口
            return null;
        }

        log.info("微信支付业务老逻辑 form:{}", JSON.toJSONString(form));
        String bizSerial = form.getBizSerial();
        if (StringUtils.isBlank(bizSerial)) {
            throw new CjjClientException(ErrorResponseConstants.WE_CHAT_BIZ_SERIAL_EMPTY_CODE, ErrorResponseConstants.WE_CHAT_BIZ_SERIAL_EMPTY_MSG);
        }

        String lockKey = "PAYMENT:WE_CHAT_PAY:" + bizSerial;
        try {
            distributedLock.lock(lockKey);
            // 判断交易是否重复
            Optional<String> merchSerialOpt = checkTransExist(bizSerial, ThirdPartyChannel.WeChat, TransType.USER_PAY, null);
            if (merchSerialOpt.isPresent()) {
                log.warn("微信支付业务流水号重复.merchSerial:{}, form:{}", merchSerialOpt.get(), JSON.toJSONString(form));
                return merchSerialOpt.get();
            }

            // 交易数据落表
            return insertUnknownTransInfo(form);
        } catch (Exception e) {
            log.error("微信支付异常. form:{}", JSON.toJSONString(form), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }

    @Override
    public String buildOutTradeNoPaymentTransV2(ThirdPayParamsForm form) {
        // 生成bizSerial
        if (!EnumUtils.isValidEnum(ThirdAppPayBizTypeEnum.class, form.getBizType())) {
            // form.getTradeType() 无效 时默认值为 ThirdAppPayBizTypeEnum.PAY
            form.setBizType(ThirdAppPayBizTypeEnum.PAY.name());
        }
        String bizSerial = fetchDataService.queryChannelSerialNo(ThirdPartyChannel.WeChat, ThirdAppPayBizTypeEnum.valueOf(form.getBizType()));
        form.setBizSerial(bizSerial);

        return buildOutTradeNoPaymentTrans(form);
    }

    /**
     * 落payment_trans 及 trans_log
     *
     * @param form
     * @return 订单号
     */
    public String insertUnknownTransInfo(ThirdPayParamsForm form) {
        // 落payment_trans 及 trans_log
        Date merchDay = new Date();
        // merch_serial
        String merchSerial = querySerialNo(form.getEntityTypeEnum());

        // insert unknown payment_trans
        PaymentTransInfo paymentTransInfo = insertUnknownPaymentTrans(form, merchDay, merchSerial);

        // insert trans_log
        TransLog transLog = insertUnknownTransLog(form, paymentTransInfo.getOrderNo(), merchDay, merchSerial);

        // insert extend info
        saveExtendInfo(transLog.getTransSerial(), form);

        // insert 交易明细
        transLogDetailService.saveTransLogDetail(transLog, form.getTransDetail(), ParameterThreadLocal.getRequestChannel());

        return merchSerial;
    }

    /**
     * insert unknown trans_log
     *
     * @param form
     * @param orderNo
     */
    @SuppressWarnings("Duplicates")
    private TransLog insertUnknownTransLog(ThirdPayParamsForm form, String orderNo, Date merchDay, String merchSerial) {
        TransLog transLog = new TransLog();
        transLog.setBizSerial(form.getBizSerial());
        transLog.setOrderNo(orderNo);
        transLog.setMerchSerial(merchSerial);

        transLog.setAmount((new BigDecimal(form.getTotalAmount()).multiply(new BigDecimal(100))).intValue());
        JSONObject jsonObject = JSONObject.parseObject(form.getPassbackParams());

        transLog.setMerchDate(merchDay);
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setThirdPartyChannel(ThirdAppPayEnum.WeChat.toString());
        String transSerial = UUID.randomUUID().toString();
        transLog.setTransSerial(transSerial);
        transLog.setUid(jsonObject.getString("uid"));
        transLog.setCertificateNo(form.getOpenid());
        transLog.setCertificateType(CertificateType.WECHAT_OPENID.name());
        transLog.setTransType(TransType.USER_PAY.toString());
        String bizCode = form.getBizCode();
        transLog.setBizCode(bizCode);
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            transLog.setTransactionChannelSource(form.getTransactionChannelSource());
        }

        // 找不到merchantId, 不影响存数据
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        WeChatConfig weChatConfig = getWeChatConfigByRc(requestChannel, bizCode);
        if (weChatConfig != null) {
            transLog.setMerchId(weChatConfig.getMchId());
        }

        transLogMapper.insertSelective(transLog);
        return transLog;
    }

    /**
     * insert unknown payment_trans
     *
     * @param form
     * @param merchDay
     * @return
     */
    @SuppressWarnings("Duplicates")
    private PaymentTransInfo insertUnknownPaymentTrans(ThirdPayParamsForm form, Date merchDay, String merchSerial) {
        String orderNo = paymentSequenceService.getPaymentTransSerialNo();

        PaymentTransInfo initPaymentTransBo = new PaymentTransInfo();
        initPaymentTransBo.setOrderNo(orderNo);
        initPaymentTransBo.setBizSerial(form.getBizSerial());
        initPaymentTransBo.setThirdPartyMerchSerial(merchSerial);
        initPaymentTransBo.setCertificateNo(form.getOpenid());
        initPaymentTransBo.setCertificateType(CertificateType.WECHAT_OPENID.name());
        JSONObject jsonObject = JSONObject.parseObject(form.getPassbackParams());
        initPaymentTransBo.setUid(jsonObject.getString("uid"));
        initPaymentTransBo.setThirdPartyMerchDay(merchDay);
        initPaymentTransBo.setResult(TransResultStatus.UNKNOWN.name());
        initPaymentTransBo.setAmount((new BigDecimal(form.getTotalAmount()).multiply(new BigDecimal(100))).longValue());
        initPaymentTransBo.setThirdPartyChannel(ThirdAppPayEnum.WeChat.toString());
        String bizCode = form.getBizCode();
        initPaymentTransBo.setBizCode(bizCode);
        initPaymentTransBo.setTransType(TransType.USER_PAY.toString());
        if (!StringUtils.isBlank(form.getTransactionChannelSource())) {
            initPaymentTransBo.setTransactionChannelSource(form.getTransactionChannelSource());
        }
        // 找不到merchantId, 不影响存数据
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        WeChatConfig weChatConfig = getWeChatConfigByRc(requestChannel, bizCode);
        if (weChatConfig != null) {
            initPaymentTransBo.setThirdPartyMerchId(weChatConfig.getMchId());
        }

        paymentTransRepository.insert(initPaymentTransBo, TransType.USER_PAY, AsyncFlag.SYNC);
        return initPaymentTransBo;
    }

    private void saveExtendInfo(String transSerial, ThirdPayParamsForm form) {
        if (StringUtils.isBlank(form.getPassbackParams())) {
            return;
        }
        JSONObject jsonObject = JSONObject.parseObject(form.getPassbackParams());
        Object stagePlanList = jsonObject.get(TransLogsExtendKey.KEY_PLAN_LIST);
        if (stagePlanList != null) {
            TransLogExtend planListExtend = new TransLogExtend();
            planListExtend.setTransLogId(transSerial);
            planListExtend.setKey(TransLogsExtendKey.KEY_PLAN_LIST);
            planListExtend.setValue(stagePlanList.toString());
            transLogExtendMapper.insertSelective(planListExtend);
        }

    }

    public String getPayBizSerial() {
        Map<String, Object> sequenceMap = sequenceClient.getBatchSeqNum(SEQUENCE_WECHAT_PAY_KEY);
        List<String> seqParams = Lists.newArrayList((String) sequenceMap.get("date"), String.valueOf(sequenceMap.get("value")));
        return paymentConfigs.getWeChatSerialPrefix() + SEQUENCE_WECHAT_PAY_PREFIX + Joiner.on("-").join(seqParams);
    }

    public String getRefundBizSerial() {
        Map<String, Object> sequenceMap = sequenceClient.getBatchSeqNum(SEQUENCE_WECHAT_REFUND_KEY);
        List<String> seqParams = Lists.newArrayList((String) sequenceMap.get("date"), String.valueOf(sequenceMap.get("value")));
        return paymentConfigs.getWeChatSerialPrefix() + SEQUENCE_WECHAT_REFUND_PREFIX + Joiner.on("-").join(seqParams);
    }

    private WeChatCreateOrderParam buildCreateOrderRequest(ThirdPayParamsForm paramsForm, WeChatConfig weChatConfig) {
        WeChatCreateOrderParam weChatCreateOrderParam = new WeChatCreateOrderParam();
        weChatCreateOrderParam.setAppId(weChatConfig.getAppId());
        weChatCreateOrderParam.setMchId(weChatConfig.getMchId());
        weChatCreateOrderParam.setNonceStr(RandomUtil.generateUpperString(NONCE_STR_LENGTH));
        weChatCreateOrderParam.setBody(paramsForm.getBody());
        weChatCreateOrderParam.setTotalFee(transformTotalFee(paramsForm.getTotalAmount()));
        weChatCreateOrderParam.setSpBillCreateIp(paramsForm.getClientIp());
        // todo-gzz 订单表逻辑中使用流水号字段:merchSerial 老逻辑中使用流水号字段:bizSerial
        weChatCreateOrderParam.setOutTradeNo(paramsForm.getOutTradeNo());
        weChatCreateOrderParam.setNotifyUrl(callBackNotifyUrl);
        weChatCreateOrderParam.setTradeType("APP");
        if (!StringUtils.isBlank(paramsForm.getTradeType())) {
            weChatCreateOrderParam.setTradeType(paramsForm.getTradeType());
        }
        if (!StringUtils.isBlank(paramsForm.getOpenid())) {
            weChatCreateOrderParam.setOpenid(paramsForm.getOpenid());
        }
        weChatCreateOrderParam.setLimitPay("no_credit");
        weChatCreateOrderParam.setCreatedAt(DateUtil.getNow(PATTERN));
        Integer timeout = weChatConfig.getTimeout() < 5 ? 5 : weChatConfig.getTimeout();
        String expiredAtStr = DateUtil.dateToString(DateUtil.addAndSubtractMin(timeout), PATTERN);
        weChatCreateOrderParam.setExpiredAt(expiredAtStr);
        weChatCreateOrderParam.setSign(SignUtil.getWeChatSign(weChatCreateOrderParam, weChatConfig.getKey()));
        return weChatCreateOrderParam;
    }

    /**
     * 构建微信支付订单查询请求
     */
    private WeChatOrderQueryParam buildOrderQueryRequest(String outTradeNo, WeChatConfig weChatConfig) {
        WeChatOrderQueryParam weChatOrderQueryParam = WeChatOrderQueryParam.builder().build();
        weChatOrderQueryParam.setAppId(weChatConfig.getAppId());
        weChatOrderQueryParam.setMchId(weChatConfig.getMchId());
        weChatOrderQueryParam.setOutTradeNo(outTradeNo);
        weChatOrderQueryParam.setNonceStr(RandomUtil.generateUpperString(NONCE_STR_LENGTH));
        weChatOrderQueryParam.setSign(SignUtil.getWeChatSign(weChatOrderQueryParam, weChatConfig.getKey()));
        return weChatOrderQueryParam;
    }

    private int transformTotalFee(String totalFee) {
        return ((new BigDecimal(totalFee)).multiply(new BigDecimal("100"))).intValue();
    }

    private WeChatInvokePayParam buildInvokePayParam(WeChatCreateOrderResponse weChatCreateOrderResponse, WeChatConfig weChatConfig) {
        WeChatInvokePayParam weChatInvokePayParam = new WeChatInvokePayParam();
        weChatInvokePayParam.setAppId(weChatCreateOrderResponse.getAppId());
        weChatInvokePayParam.setPartnerId(weChatCreateOrderResponse.getMchId());
        weChatInvokePayParam.setPrepayId(weChatCreateOrderResponse.getPrepayId());
        weChatInvokePayParam.setNonceStr(RandomUtil.generateString(32));
        weChatInvokePayParam.setTimestamp(String.valueOf(System.currentTimeMillis() / 1000));
        weChatInvokePayParam.setSign(SignUtil.getWeChatSign(weChatInvokePayParam, weChatConfig.getKey()));
        return weChatInvokePayParam;
    }

    private WeChatJSAPIInvokePayParam buildJSAPIInvokePayParam(WeChatCreateOrderResponse weChatCreateOrderResponse, WeChatConfig weChatConfig) {
        WeChatJSAPIInvokePayParam weChatJSAPIInvokePayParam = new WeChatJSAPIInvokePayParam();
        weChatJSAPIInvokePayParam.setAppId(weChatCreateOrderResponse.getAppId());
        weChatJSAPIInvokePayParam.setTimestamp(String.valueOf(System.currentTimeMillis() / 1000));
        weChatJSAPIInvokePayParam.setNonceStr(RandomUtil.generateString(32));
        weChatJSAPIInvokePayParam.setPackageStr(StringUtils.join(weChatJSAPIInvokePayParam.getPackageStr(), weChatCreateOrderResponse.getPrepayId()));
        weChatJSAPIInvokePayParam.setSign(SignUtil.getWeChatSign(weChatJSAPIInvokePayParam, weChatConfig.getKey()));

        return weChatJSAPIInvokePayParam;
    }

    private Map<String, String> buildResultMap(WeChatInvokePayParam weChatInvokePayParam) {
        Map<String, String> resultMap = Maps.newHashMap();
        resultMap.put("appId", weChatInvokePayParam.getAppId());
        resultMap.put("partnerId", weChatInvokePayParam.getPartnerId());
        resultMap.put("prepayId", weChatInvokePayParam.getPrepayId());
        resultMap.put("package", weChatInvokePayParam.getPackageStr());
        resultMap.put("nonceStr", weChatInvokePayParam.getNonceStr());
        resultMap.put("timeStamp", weChatInvokePayParam.getTimestamp());
        resultMap.put("sign", weChatInvokePayParam.getSign());
        return resultMap;
    }

    private Map<String, String> buildJSAPIResultMap(WeChatJSAPIInvokePayParam weChatJSAPIInvokePayParam, WeChatCreateOrderResponse weChatCreateOrderResponse) {
        Map<String, String> resultMap = Maps.newHashMap();
        resultMap.put("appId", weChatCreateOrderResponse.getAppId());
        resultMap.put("partnerId", weChatCreateOrderResponse.getMchId());
        resultMap.put("prepayId", weChatCreateOrderResponse.getPrepayId());
        resultMap.put("package", weChatJSAPIInvokePayParam.getPackageStr());
        resultMap.put("nonceStr", weChatJSAPIInvokePayParam.getNonceStr());
        resultMap.put("timeStamp", weChatJSAPIInvokePayParam.getTimestamp());
        resultMap.put("sign", weChatJSAPIInvokePayParam.getSign());
        return resultMap;
    }

    /**
     * 获取微信配置, 找不到报错
     *
     * @param bizSerial
     * @param bizCode
     * @return
     */
    public WeChatConfig getWeChatConfigByBizSerial(String bizSerial, String bizCode) {
        if (!CollectionUtils.isEmpty(paymentConfigs.getWeChatMainAppUseBizCodes())
                && paymentConfigs.getWeChatMainAppUseBizCodes().contains(bizCode)) {
            return getWeChatConfigByBizCode(bizCode);
        }

        TransLogDetail transLogDetail = transLogDetailService.getTransLogDetail(bizSerial, ThirdAppPayEnum.WeChat.toString());
        String requestChannel = null;
        if (transLogDetail != null) {
            requestChannel = transLogDetail.getRequestChannel();
        }

        if (isMainApp(requestChannel)) {
            return getWeChatConfigByBizCode(bizCode);
        } else {
            return getMajiabaoWeChatConfig(requestChannel, bizCode);
        }
    }

    /**
     * 根据马甲包获取微信配置, 找不到报错
     *
     * @param requestChannel
     * @param bizCode
     * @return
     */
    public WeChatConfig getWeChatConfigByRc(String requestChannel, String bizCode) {
        if (isMainApp(requestChannel)) {
            return getWeChatConfigByBizCode(bizCode);
        } else {
            return getMajiabaoWeChatConfig(requestChannel, bizCode);
        }
    }

    private boolean isMainApp(String requestChannel) {
        if (StringUtils.isBlank(requestChannel)) {
            // 使用主包配置
            return true;
        }

        if (paymentConfigs.getUseMaJiaBaoWeChatPayConfigChannel().contains(requestChannel)) {
            // 强制使用马甲包配置
            return false;
        }

        // 使用主包配置
        return requestChannel.equals(StringUtils.substringBefore(requestChannel, "_"));
    }

    /**
     * 根据bizCode获取微信配置, 找不到报错
     *
     * @param bizCode
     * @return
     */
    public WeChatConfig getWeChatConfigByBizCode(String bizCode) {
        Map<String, WeChatConfig> weChatConfigMap = paymentConfigs.getWeChatPayConfig();
        if (!CollectionUtils.isEmpty(weChatConfigMap)) {
            WeChatConfig commonConfig = weChatConfigMap.get(WE_CHAT_COMMON_CONFIG);
            WeChatConfig selfConfig = weChatConfigMap.get(bizCode);
            if (selfConfig != null) {
                selfConfig.fillCommonConfigValue(commonConfig);
                return selfConfig;
            }
        }

        log.error("该bizCode的微信配置项找不到, bizCode: {}", bizCode);
        throw new CjjServerException(ErrorResponseConstants.BIZTYPE_ERROR_CODE, ErrorResponseConstants.BIZTYPE_ERROR_MESSAGE);
    }

    /**
     * 根据requestChannel和bizCode获取马甲包微信支付配置, 找不到报错
     *
     * @param requestChannel
     * @param bizCode
     * @return
     */
    private WeChatConfig getMajiabaoWeChatConfig(String requestChannel, String bizCode) {
        Map<String, Map<String, WeChatConfig>> majiabaoConfig = paymentConfigs.getMajiabaoWeChatPayConfig();
        if (!CollectionUtils.isEmpty(majiabaoConfig)) {
            WeChatConfig commonConfig = majiabaoConfig.get(WE_CHAT_COMMON_CONFIG).get(WE_CHAT_COMMON_CONFIG);
            Map<String, WeChatConfig> selfConfigMap = majiabaoConfig.get(requestChannel);

            if (!CollectionUtils.isEmpty(selfConfigMap) && selfConfigMap.get(bizCode) != null) {
                WeChatConfig selfConfig = selfConfigMap.get(bizCode);
                selfConfig.fillCommonConfigValue(commonConfig);
                return selfConfig;
            }
        }

        log.error("该bizCode的微信配置项找不到, bizCode:{}, requestChannel:{}", bizCode, requestChannel);
        throw new CjjServerException(ErrorResponseConstants.BIZTYPE_ERROR_CODE, ErrorResponseConstants.BIZTYPE_ERROR_MESSAGE);
    }

    /**
     * 根据交易流水号获取微信签名Key
     *
     * @param bizSerial
     * @return
     */
    public String getWeChatSignKey(String bizSerial) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (!CollectionUtils.isEmpty(transLogs)
                && !CollectionUtils.isEmpty(paymentConfigs.getWeChatMainAppUseBizCodes())
                && paymentConfigs.getWeChatMainAppUseBizCodes().contains(transLogs.get(0).getBizCode())) {
            return getWeChatConfigByBizCode(transLogs.get(0).getBizCode()).getKey();
        }

        String bizCode = null;
        TransLogDetail transLogDetail = transLogDetailService.getTransLogDetail(bizSerial, ThirdAppPayEnum.WeChat.toString());
        if (transLogDetail != null) {
            bizCode = transLogDetail.getBizCode();
        }
        WeChatConfig weChatConfig = getWeChatConfigByBizSerial(bizSerial, bizCode);
        return weChatConfig.getKey();
    }

    /**
     * 根据交易流水号获取微信签名Key
     *
     * @param merchSerial
     * @return
     */
    public String getWeChatSignKeyPaymentTrans(String merchSerial) {
        Optional<PaymentTransInfo> paymentTransInfoOpt = paymentTransRepository.getOneByThirdPartyMerchSerial(merchSerial, cn.caijiajia.payment.common.constant.TransType.USER_PAY, ThirdPartyChannel.WeChat);

        if (!paymentTransInfoOpt.isPresent()) {
            return null;
        }

        PaymentTransInfo paymentTransInfo = paymentTransInfoOpt.get();
        if (!CollectionUtils.isEmpty(paymentConfigs.getWeChatMainAppUseBizCodes())
                && paymentConfigs.getWeChatMainAppUseBizCodes().contains(paymentTransInfo.getBizCode())) {
            return getWeChatConfigByBizCode(paymentTransInfo.getBizCode()).getKey();
        }

        String bizCode = null;
        TransLogDetail transLogDetail = transLogDetailService.getTransLogDetail(paymentTransInfo.getBizSerial(), ThirdAppPayEnum.WeChat.toString());
        if (transLogDetail != null) {
            bizCode = transLogDetail.getBizCode();
        }
        WeChatConfig weChatConfig = getWeChatConfigByBizSerial(paymentTransInfo.getBizSerial(), bizCode);
        return weChatConfig.getKey();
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
     * 获取商户流水号
     *
     * @deprecated 请使用 {@link #querySerialNo(EntityTypeEnum)} 方法，支持多主体
     */
    @Deprecated
    public String querySerialNo() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.WECHAT_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = WECHAT_MERCH_SERIAL_PRE + DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%016d", merchSerial);
        if (!LitePayUtils.isProduction(env)) {
            return SIT_ENV_FLAG_PRE + serialStr;
        }
        return serialStr;
    }


    String doPostXmlUtf8(String url, String xmlContent) {
        omitAttachedStatisticsParamOnce();
        String resp = httpClientServiceTemplate.execute("egressgateway", url, "POST", xmlContent, null, HttpMediaTypeConstant.MEDIA_TYPE_XML);
        PAY_LOG.info(LiteLogPayLoad.of("「egressgateway doPostXmlUtf8」" + resp, xmlContent));
        return resp;
    }

    private void omitAttachedStatisticsParamOnce() {
        HttpClientThreadLocal.setAttachedStatisticsParam(false);
    }

    /**
     * getAppParamV3接口逻辑
     *
     * @return
     */
    private boolean appParamV3(String interfaceVersion) {
        if (InterfaceVersionConstant.APP_PAY_PARAMS_V3.equals(interfaceVersion)) {
            // v3接口
            return true;
        }
        return false;
    }

    /**
     * 获取支付宝SDK支付请求参数
     *
     * @param thirdPayParamsForm
     * @return
     */
    private Map<String, String> getUserPayAppParam(ThirdPayParamsForm thirdPayParamsForm) {

        // 构建 PreUserPayBo
        PreUserPayBo preUserPayBo = buildPreUserPayBo(thirdPayParamsForm);

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.WEIXINPAY_INSERT_TRANS_LOG_DETAIL, thirdPayParamsForm.getUid())) {
            preUserPayBo.setTransDetail(null);
        }
        // 预支付申请
        PreUserPayResultBo preUserPayResultBo = weiXinPayUserPayServiceImpl.preApply(preUserPayBo);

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
     * @param thirdPayParamsForm
     * @return
     */
    private PreUserPayBo buildPreUserPayBo(ThirdPayParamsForm thirdPayParamsForm) {

        PreUserPayBo preUserPayBo = new PreUserPayBo();
        preUserPayBo.thirdPayParamsForm2PreUserPaySubmitBo(thirdPayParamsForm);
        // 支付渠道编码
        preUserPayBo.setThirdPartyChannel(ThirdPartyChannel.WEIXINPAY);
        // 业务场景
        preUserPayBo.setRealChannel(ThirdPartyChannel.WEIXINPAY_SDK);
        // 传给支付渠道交易流水号
        preUserPayBo.setThirdPartyMerchSerial(querySerialNo(thirdPayParamsForm.getEntityTypeEnum()));
        // 商户号
        String merchantId = queryMerchantId(thirdPayParamsForm.getBizCode(), ThirdPartyChannel.WEIXINPAY);
        preUserPayBo.setThirdPartyMerchId(merchantId);
        // 请求来源
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        preUserPayBo.setRequestChannel(requestChannel);
        // appId
        UserPayConfigV2.RealChannelConfig realChannelConfigMap = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(ThirdPartyChannel.WEIXINPAY, ThirdPartyChannel.WEIXINPAY_SDK);
        UserPayConfigV2.RequestChannelConfig requestChannelConfig = getWeiXinPayRequestChannelConfigOrDefault(realChannelConfigMap, requestChannel);
        preUserPayBo.setThirdPartyAppId(requestChannelConfig.getAppId());
        preUserPayBo.setMd5Key(requestChannelConfig.getMd5Key());
        // 交易申请时间
        preUserPayBo.setPreUserPayApplyTime(new Date());

        // 回调地址
        if (!StringUtils.isBlank(realChannelConfigMap.getNotifyUrl())) {
            // 渠道回调url
            preUserPayBo.setThirdPartyNotifyUrl(realChannelConfigMap.getNotifyUrl());
        }

        UserPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfigV2().getThirdPartyChannelConfig(ThirdPartyChannel.WEIXINPAY);
        // 订单过期时间
        int timeoutTimeInterval = thirdPartyChannelConfig.getTimeoutTimeInterval();
        preUserPayBo.setTimeoutTimeInterval(timeoutTimeInterval);
        // 描述
        preUserPayBo.setRemark(thirdPayParamsForm.getBody());

        // 分期明细
        preUserPayBo.setTransDetail(thirdPayParamsForm.getTransDetail());

        if (!StringUtils.isBlank(thirdPayParamsForm.getOpenid())) {
            preUserPayBo.setOpenid(thirdPayParamsForm.getOpenid());
        }
        preUserPayBo.setEntityTypeEnum(thirdPayParamsForm.getEntityTypeEnum());
        return preUserPayBo;
    }

    private String queryMerchantId(String bizCode, ThirdPartyChannel channel) {
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = payConfigFunctions.parseChannelForUserPay(channel)
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_CHANNEL_PARSE_FAILED, channel.name()));

        // bizCode，渠道，业务场景 --> 商户号
        return payConfigGather.merchantIdInitialize(bizCode, pairChannel.getLeft(), pairChannel.getRight())
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, pairChannel.toString()));
    }

    private UserPayConfigV2.RequestChannelConfig getWeiXinPayRequestChannelConfigOrDefault(UserPayConfigV2.RealChannelConfig realChannelConfig, String requestChannel) {
        if (StringUtils.isBlank(requestChannel)) {
            // 取默认值
            return realChannelConfig.getRequestChannelConfigMap().get(UserPayConfigV2.RealChannelConfig.REQUEST_CHANNEL_DEFAULT_CONFIG_KEY);
        }

        return realChannelConfig.getRequestChannelConfigMap().get(requestChannel);
    }
}
