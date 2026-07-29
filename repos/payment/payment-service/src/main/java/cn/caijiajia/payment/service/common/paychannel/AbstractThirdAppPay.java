package cn.caijiajia.payment.service.common.paychannel;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayTransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;

import java.util.Date;
import java.util.Map;

/**
 * @date 2021-09-14 15:21
 */
public class AbstractThirdAppPay implements ThirdAppPay {

    @Override
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {
        throw new UnsupportedOperationException("不支持 getPayParams");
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
    public TransResult syncPaymentTrans(PaymentTrans paymentTrans) {
        throw new UnsupportedOperationException("不支持 syncPaymentTrans");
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
        throw new UnsupportedOperationException("不支持 buildOutTradeNoPaymentTrans");
    }

    @Override
    public String buildOutTradeNoPaymentTransV2(ThirdPayParamsForm form) {
        throw new UnsupportedOperationException("不支持 buildOutTradeNoPaymentTransV2");
    }
}
