package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateAccountQueryReq;
import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateMerchPayResultReq;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateAccountQueryResp;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateMerchPayResultResp;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateMerchPaySubmitResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2019-08-09
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_CORPORATE_MERCH_PAY)
public interface CorporatePayFeignClient {

    /**
     * 对公打款提交
     * 使用 cn.caijiajia.payment.common.req.merchpay.CorporateMerchPaySubmitReq
     */
    @PostMapping(value = "merch_pay/submit")
    CorporateMerchPaySubmitResp merchPaySubmit(@Valid @RequestBody PaymentCipherReq req);

    /**
     * 对公打款查询
     */
    @PostMapping(value = "merch_pay/result")
    CorporateMerchPayResultResp merchPayResult(@Valid @RequestBody CorporateMerchPayResultReq req);

    /**
     * 对公账户信息查询
     */
    @PostMapping(value = "account_query")
    CorporateAccountQueryResp accountQuery(@Valid @RequestBody CorporateAccountQueryReq req);

}
