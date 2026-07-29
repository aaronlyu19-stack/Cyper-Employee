package cn.caijiajia.fundcore.util;


import cn.caijiajia.bankgateway.common.bo.PaymentResultBo;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.gateway.payment.PaymentAdapter;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
public class DockingPaymentDelegator {
    private static final String URI_USER_PAY = "/userPay";
    private static final String URI_SEARCH_LOG = "/searchLog";
    private static final String URI_ASYNC_USER_PAY = "/asyncUserPay";
    private static final Integer TIMEOUT_LENGTH = 2000;
    @Autowired
    private BankDockingCryptoUtils cryptoUtils;
    private static final Integer SYNC_LOG_TIMEOUT = 2000;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private PaymentAdapter paymentAdapter;

    public DockingPaymentDelegator() {
    }

    public PaymentResultBo userPay(Integer amount, String cardNo, UserApplyInfoResp user, String transLogId, String orderBank, Boolean waitResult, List<Integer> shareAmounts) {

        String interfaceUrl = URI_USER_PAY;
        if (!waitResult) {
            interfaceUrl = URI_ASYNC_USER_PAY;
        }
        return this.callPayment(amount, cardNo, user, transLogId, orderBank, interfaceUrl, waitResult, shareAmounts);

    }


    public PaymentResultBo searchLog(String transLogId, boolean isForce) {
        PaymentResultResp paymentResult = paymentFeignClient.getPaymentResult(transLogId);
        return PaymentResultBo.builder()
                .channels(paymentResult.getChannels())
                .merchSerial(paymentResult.getMerchSerial())
                .code(paymentResult.getCode())
                .message(paymentResult.getMessage())
                .transSerial(paymentResult.getTransSerial())
                .result(paymentResult.getResult().name())
                .build();
    }

    private PaymentResultBo callPayment(Integer amount, String cardNo, UserApplyInfoResp user, String transLogId, String orderBank, String interfaceUrl, Boolean waitResult, List<Integer> shareAmounts) {
        Map<String, Object> requestParams = new HashMap();
        requestParams.put("uid", user.getUid());
        requestParams.put("amount", amount);
        requestParams.put("cardNo", cardNo);
        requestParams.put("certificateNo", user.getIdentificationNo());
        requestParams.put("name", user.getName());
        if (CollectionUtils.isNotEmpty(shareAmounts)) {
            requestParams.put("shareAmounts", shareAmounts);
        }
        //以下是默认值
        requestParams.put("certificateType", "ID_CARD");
        requestParams.put("cardType", "DEBIT");
        requestParams.put("bizCode", orderBank);
        requestParams.put("bizSerial", transLogId);
        Map<String, Object> encrypt = this.cryptoUtils.encryptBody(requestParams, orderBank);
        encrypt.put("bizCode", orderBank);
        PaymentCipherReq paymentReq = PaymentCipherReq.builder()
                .bank(orderBank)
                .bizCode(orderBank)
                .context((String) encrypt.get("context"))
                .version((String) encrypt.get("version"))
                .build();
        PaymentResultResp paymentResultResp;
        if (!waitResult) {
            HttpClientThreadLocal.setConnectTimeout(TIMEOUT_LENGTH);
            HttpClientThreadLocal.setReadTimeout(SYNC_LOG_TIMEOUT);
            paymentResultResp = paymentFeignClient.userPay(paymentReq);
        } else {
            paymentResultResp = paymentFeignClient.asyncUserPay(paymentReq);
        }
        return PaymentResultBo.builder()
                .result(paymentResultResp.getResult().name())
                .transSerial(paymentResultResp.getTransSerial())
                .message(paymentResultResp.getMessage())
                .code(paymentResultResp.getCode())
                .merchSerial(paymentResultResp.getMerchSerial())
                .channels(paymentResultResp.getChannels())
                .build();
    }

}
