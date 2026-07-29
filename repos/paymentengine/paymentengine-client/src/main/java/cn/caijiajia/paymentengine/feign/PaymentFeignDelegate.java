package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.payment.common.req.AppPayRefundReq;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateMerchPayResultReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateMerchPayResultResp;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateMerchPaySubmitResp;
import cn.caijiajia.paymentengine.domain.bo.pay.WeChatTransResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(value = "payment",path = "/payment")
public interface PaymentFeignDelegate {

    @RequestMapping(value = "/merchPay", method = RequestMethod.POST)
    PaymentResultResp merchPay(@RequestBody PaymentCipherReq paymentCipherReq);

    @RequestMapping(value = "/searchLog", method = RequestMethod.GET)
    PaymentResultResp getPaymentResult(@RequestParam Map<String, String> paymentResultReq);

    @RequestMapping(value = "/merchId", method = RequestMethod.GET)
    String getMerchIdByBizSerial(@RequestParam Map<String, String> bizSerial);

    @RequestMapping(value = "/corporate_merch_pay/merch_pay/submit", method = RequestMethod.POST)
    CorporateMerchPaySubmitResp merchPaySubmit(@RequestBody PaymentCipherReq req);

    @RequestMapping(value = "/corporate_merch_pay/merch_pay/result", method = RequestMethod.POST)
    CorporateMerchPayResultResp merchPayResult(@RequestBody CorporateMerchPayResultReq req);

    @RequestMapping(value = "/appPayRefund", method = RequestMethod.POST)
    PaymentResultResp appPayRefund(@RequestBody AppPayRefundReq appPayRefundReq);

    @RequestMapping(value = "/syncRefund", method = RequestMethod.GET)
    PaymentResultResp getAppPayRefundResult(@RequestParam Map<String, String> appPayRefundResultReq);

    @RequestMapping(value = "/userPay", method = RequestMethod.POST)
    PaymentResultResp userPay(@RequestBody PaymentCipherReq paymentCipherReq);

    @PutMapping(value = "/wechat/refund")
    WeChatTransResult weChatPayRefund(@RequestBody Map<String, Object> requestParams);

    @GetMapping(value = "/getAppPayParams")
    Map<String, String> getAppPayParam(@RequestParam Map<String, String> requestParams);
}
