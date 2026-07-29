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
 * Created by roderickWang on 3/6/17.
 */
public interface ThirdAppPay {

    Map<String, String> getPayParams(ThirdPayParamsForm paramsForm);

    Map<String, String> getPayParamsCGV2(ThirdPayParamsForm paramsForm);

    AppPayTransResult syncTrans(TransLog transLog);

    /**
     * user_pay 同步交易结果
     *
     * @m paymentTrans
     * @return
     */
    TransResult syncPaymentTrans(PaymentTrans paymentTrans);

    /**
     * merch_pay 退款结果同步
     *
     * @param paymentTrans
     * @return
     */
    TransResult syncMerchPayTransResult(PaymentTrans paymentTrans);

    TransResultStatus refund(String originBizSerial, String amount, String reason, String bizSerial, Date merchDate);

    AppPayTransResult refundV2(String originBizSerial, String amount, String reason, String bizSerial, Date merchDate);

    String buildOutTradeNoPaymentTrans(ThirdPayParamsForm form);

    String buildOutTradeNoPaymentTransV2(ThirdPayParamsForm form);
}
