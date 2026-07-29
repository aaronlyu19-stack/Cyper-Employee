package cn.caijiajia.payment.service.common.paychannel.nowpay.service;

import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PayChannelBaseConfig;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.manage.payconfig.impl.PayChannelConfigFunctions;
import cn.caijiajia.payment.service.common.paychannel.nowpay.client.INowPayClient;
import cn.caijiajia.payment.service.common.paychannel.nowpay.client.NowPayDelegator;
import cn.caijiajia.payment.service.common.paychannel.nowpay.client.impl.NowPayPayGwClient;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.Md5Facade;
import cn.caijiajia.payment.util.NowPayUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.TimeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/6
 */
@Slf4j
@Service
public class NowPayV3Service {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final String TRANS_LOG_EXTEND_FLAG = "nowPayV3";

    @Autowired
    private NowPayDelegator nowPayDelegator;

    @Autowired
    private NowPayProperties nowPayProperties;

    @Autowired
    private PayChannelConfigFunctions payChannelConfigFunctions;

    @Resource(type = NowPayPayGwClient.class)
    private INowPayClient nowPayClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    public boolean osVersionV3() {
        PayChannelBaseConfig.NowPayBaseConfig config = payChannelConfigFunctions.safetyNowPayChannelBaseConfig();
        Map<String, Integer> map = config.getVersionControlV3();
        String os = ParameterThreadLocal.getOs();
        Integer iv = ParameterThreadLocal.getIv();
        if (os == null && iv == null) {
            PAY_LOG.warn(null, "现在支付客户端版本控制无效，因为未传人客户端版本信息");
            return false;
        }
        return map != null && map.get(os) != null && map.get(os) <= iv;
    }

    /**
     * 现在支付获取支付参数「V3」
     */
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {
        Map<String, String> params = Maps.newHashMap();
        params.put("funcode", PaymentConstants.NOW_PAY_FUN_CODE);
        params.put("version", PaymentConstants.NOW_PAY_V3_VERSION);
        params.put("appId", nowPayProperties.getAppId());
        params.put("mhtOrderNo", paramsForm.getOutTradeNo());
        params.put("mhtOrderName", paramsForm.getSubject());
        params.put("mhtOrderType", PaymentConstants.NOW_PAY_V3_ORDER_TYPE);
        params.put("mhtCurrencyType", PaymentConstants.NOW_PAY_RMB_CODE);
        params.put("mhtOrderAmt", String.valueOf((new BigDecimal(paramsForm.getTotalAmount()).multiply(new BigDecimal(100))).intValue()));
        if (paymentConfigs.getNowPayMock() == 1) {
            params.put("mhtOrderAmt", "1");
        }
        params.put("mhtOrderDetail", paramsForm.getBody());
        params.put("mhtOrderTimeOut", String.valueOf(paymentConfigs.getNowPayTimeout()));
        params.put("mhtOrderStartTime", DATE_TIME_FORMATTER.format(LocalDateTime.now()));
        params.put("notifyUrl", nowPayProperties.calcNotifyUrl());
        params.put("mhtCharset", GlobalConstants.UTF_8);
        params.put("deviceType", PaymentConstants.NOW_PAY_DEVICE_TYPE);
        params.put("payChannelType", NowPayUtils.calcPayChannelType(paramsForm));
        params.put("mhtReserved", paramsForm.getPassbackParams());
        params.put("mhtSignType", PaymentConstants.NOW_PAY_SIGN_TYPE);
        String paramEncode = nowPayProperties.calcParamsEncoded(params);

        Map<String, String> result = Maps.newHashMap();
        result.put("param", paramEncode + "mhtSignature=" + Md5Facade.getFormDataParamMd5(params, nowPayProperties.getSecretKey(), GlobalConstants.UTF_8));
        return result;
    }

    public AppPayTransResult getSyncResult(String bizSerial, Date crtAt) {
        Map<String, String> req = Maps.newHashMap();
        req.put("funcode", "MQ002");
        req.put("version", PaymentConstants.NOW_PAY_V3_VERSION);
        req.put("deviceType", PaymentConstants.NOW_PAY_DEVICE_TYPE);
        req.put("appId", nowPayProperties.getAppId());
        req.put("mhtOrderNo", bizSerial);
        req.put("mhtCharset", GlobalConstants.UTF_8);
        req.put("mhtSignType", PaymentConstants.NOW_PAY_SIGN_TYPE);

        req.put("mhtSignature", Md5Facade.getFormDataParamMd5(req, nowPayProperties.getSecretKey(), GlobalConstants.UTF_8));
        String result = nowPayClient.doPostPayQuery(req);
        Map<String, String> resultMap = nowPayDelegator.validateDecodeResultByVersion(result);
        String transStatus = resultMap.get("tradeStatus");
        String thirdPartySerial = resultMap.get("nowPayOrderNo");

        // tod-gzz: error 查询超时置失败
        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        if (PaymentConstants.NOW_PAY_SYNC_SUCCESS.equals(transStatus)) {
            transResultStatus = TransResultStatus.SUCCESS;
        } else if (PaymentConstants.NOW_PAY_SYNC_FAILED.equals(transStatus)) {
            transResultStatus = TransResultStatus.FAILED;
        } else {
            // 自己配置的unknown置失败时间不能小于支付时订单时效时间
            Map<String, Integer> channelTradeUnknownHoldTime = paymentConfigs.getChannelTradeUnknownHoldTime();
            Integer nowPayUnknownHoldConfigHour = channelTradeUnknownHoldTime.get(ThirdPartyChannel.NowPay.name());
            int nowPayUnknownHoldHour = (nowPayUnknownHoldConfigHour * 60 * 60) >= paymentConfigs.getNowPayTimeout() ? (nowPayUnknownHoldConfigHour * 60 * 60) : paymentConfigs.getNowPayTimeout();
            if (TimeUtils.overtimeBySecond(crtAt, nowPayUnknownHoldHour)) {
                // 超过支付时间
                transResultStatus = TransResultStatus.FAILED;
            }
        }

        return AppPayTransResult.builder()
            .transResultStatus(transResultStatus)
            .thirdPartySerial(thirdPartySerial)
            .message(resultMap.get("responseMsg"))
            .build();
    }

    /**
     * 如果客户端版本为v3，则传入flag
     */
    public void putFlagIfV3Version(TransLog transLog) {
        if (!osVersionV3()) {
            return;
        }
        transLog.setExtend(putVersionFlagToExtend(transLog.getExtend()));
    }

    /**
     * 如果客户端版本为v3，则传入flag
     */
    public void putFlagIfV3Version(PaymentTransInfo paymentTransInfo) {
        if (!osVersionV3()) {
            return;
        }
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        if (extend.getTransLog() == null) {
            extend.setTransLog(new PaymentTransInfo.TransLog());
        }
        PaymentTransInfo.TransLog transLog = extend.getTransLog();

        transLog.setTransLogExtend(putVersionFlagToExtend(transLog.getTransLogExtend()));
    }

    public boolean containFlagFromExtend(String transLogExtend) {
        if (StringUtils.isBlank(transLogExtend)) {
            return false;
        }
        JSONObject extend = JSON.parseObject(transLogExtend);
        return extend.getBooleanValue(TRANS_LOG_EXTEND_FLAG);
    }

    private String putVersionFlagToExtend(String transLogExtend) {
        JSONObject extend;
        if (StringUtils.isBlank(transLogExtend)) {
            extend = new JSONObject();
        } else {
            extend = JSON.parseObject(transLogExtend);
        }
        extend.put(TRANS_LOG_EXTEND_FLAG, true);
        return extend.toString();
    }

}
