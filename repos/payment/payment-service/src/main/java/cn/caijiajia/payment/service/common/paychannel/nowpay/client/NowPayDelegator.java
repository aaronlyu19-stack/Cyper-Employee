package cn.caijiajia.payment.service.common.paychannel.nowpay.client;

import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.service.common.paychannel.nowpay.client.impl.NowPayPayGwClient;
import cn.caijiajia.payment.service.common.paychannel.nowpay.service.NowPayProperties;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.FormDateReportConverter;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.Md5Facade;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.TimeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author roderickWang
 * @date 3/8/17
 */
@Slf4j
@Component
public class NowPayDelegator {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private NowPayProperties nowPayProperties;

    @Resource(type = NowPayPayGwClient.class)
    private INowPayClient nowPayClient;

    @Autowired
    private PaymentConfigs paymentConfigs;

    public AppPayTransResult refundOrder(String originBizSerial, String amount, String reason, String bizSerial) {
        HashMap<String, String> req = new HashMap<>();
        req.put("funcode", "R001");
        req.put("appId", nowPayProperties.getAppId());
        // 商户订单号
        req.put("mhtOrderNo", originBizSerial);
        // 商户退款单号
        req.put("mhtRefundNo", bizSerial);
        req.put("amount", amount);
        req.put("reason", reason);
        req.put("mhtCharset", "UTF-8");
        req.put("mhtSignature", Md5Facade.getFormDataParamMd5(req, nowPayProperties.getSecretKey(), "UTF-8"));
        req.put("signType", "MD5");
        String result = nowPayClient.doPostRefund(req);
        Map<String, String> resultMap = validateDecodeResult(result);
        String tradeStatus = resultMap.get("tradeStatus");
        String thirdPartySerial = resultMap.get("nowPayOrderNo");
        String responseMsg = resultMap.get("responseMsg");

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        if (PaymentConstants.NOW_PAY_SYNC_SUCCESS.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.SUCCESS;
        } else if (PaymentConstants.NOW_PAY_SYNC_FAILED.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.FAILED;
        }

        return AppPayTransResult.builder()
                .transResultStatus(transResultStatus)
                .thirdPartySerial(thirdPartySerial)
                .message(responseMsg)
                .build();
    }

    public AppPayTransResult getSyncResult(String bizSerial, Date crtAt) {
        HashMap<String, String> req = new HashMap<>();
        req.put("funcode", "MQ002");
        req.put("appId", nowPayProperties.getAppId());
        req.put("mhtOrderNo", bizSerial);
        req.put("mhtCharset", "UTF-8");
        req.put("mhtSignature", Md5Facade.getFormDataParamMd5(req, nowPayProperties.getSecretKey(), "UTF-8"));
        req.put("mhtSignType", "MD5");
        String result = nowPayClient.doPostPayQuery(req);
        Map<String, String> resultMap = validateDecodeResult(result);
        String transStatus = resultMap.get("transStatus");
        String thirdPartySerial = resultMap.get("nowPayOrderNo");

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

    public AppPayTransResult syncRefundOrder(String bizSerial) {
        HashMap<String, String> req = new HashMap<>();
        req.put("funcode", "Q001");
        req.put("appId", nowPayProperties.getAppId());
        req.put("mhtRefundNo", bizSerial);
        req.put("mhtCharset", "UTF-8");
        req.put("mhtSignature", Md5Facade.getFormDataParamMd5(req, nowPayProperties.getSecretKey(), "UTF-8"));
        req.put("signType", "MD5");
        String result = nowPayClient.doPostRefundQuery(req);
        Map<String, String> resultMap = validateDecodeResult(result);
        String tradeStatus = resultMap.get("tradeStatus");
        String thirdPartySerial = resultMap.get("nowPayOrderNo");

        TransResultStatus transResultStatus = TransResultStatus.UNKNOWN;
        if (PaymentConstants.NOW_PAY_SYNC_SUCCESS.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.SUCCESS;
        } else if (PaymentConstants.NOW_PAY_SYNC_FAILED.equals(tradeStatus)) {
            transResultStatus = TransResultStatus.FAILED;
        }

        return AppPayTransResult.builder()
                .transResultStatus(transResultStatus)
                .thirdPartySerial(thirdPartySerial)
                .message(resultMap.get("responseMsg"))
                .build();
    }

    /**
     * signType及signature不参与验签
     */
    public Map<String, String> validateDecodeResult(String result) {
        return commonValidateDecodeResult(result, map -> map.remove("signType"));
    }

    /**
     * 新版1.0.0及1.0.3，仅signature不参与验签
     * 旧版接口，signType及signature不参与验签
     */
    public Map<String, String> validateDecodeResultByVersion(String result) {
        return commonValidateDecodeResult(result, this::removeSignTypeByVersion);
    }

    private Map<String, String> commonValidateDecodeResult(String result, Consumer<Map<String, String>> consumer) {
        String decode;
        try {
            decode = URLDecoder.decode(result, GlobalConstants.UTF_8);
        } catch (UnsupportedEncodingException e) {
            throw new CjjServerException(e);
        }

        Map<String, String> resultMap = FormDateReportConverter.safetyParseForm(decode, "UTF-8", "UTF-8");
        PAY_LOG.info("NowPay返回. result:" + JSON.toJSONString(resultMap));
        consumer.accept(resultMap);
        String signature = resultMap.remove("signature");

        boolean isValidSignature = Md5Facade.validateFormDataParamMd5(resultMap, nowPayProperties.getSecretKey(), signature);
        if (!isValidSignature) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.NOWPAY_MD5_VERIFY_SIGN_ERROR, result);
        }
        return resultMap;
    }

    private void removeSignTypeByVersion(Map<String, String> resultMap) {
        String version = resultMap.get("version");
        // 新版本signType值参与验签
        if (!StringUtils.equals(PaymentConstants.NOW_PAY_VERSION, version) && !StringUtils.equals(PaymentConstants.NOW_PAY_V3_VERSION, version)) {
            resultMap.remove("signType");
        }
    }
}
