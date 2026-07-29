package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.creditcard.*;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardPreSignCardResp;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardRepayV2Resp;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardResumeSignCardResp;
import cn.caijiajia.payment.common.resp.creditcard.CreditCardSignCardInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2019-08-09
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface CreditCardRepayFeignClient {

    /**
     * 查询信用卡还款交易签约结果
     */
    @PostMapping(value = "/signCardInfo")
    CreditCardSignCardInfoResp signCardInfo(@Valid @RequestBody CreditCardSignCardInfoReq req);

    /**
     * 信用卡还款交易预签约
     */
    @PostMapping(value = "/preSignCard")
    CreditCardPreSignCardResp preSignCard(@Valid @RequestBody CreditCardPreSignCardReq req);

    /**
     * 信用卡还款交易确认签约
     */
    @PostMapping(value = "/resumeSignCard")
    CreditCardResumeSignCardResp resumeSignCard(@Valid @RequestBody CreditCardResumeSignCardReq req);

    /**
     * 信用卡还款交易提交
     */
    @PostMapping(value = "/creditCardRepaymentV2")
    CreditCardRepayV2Resp creditCardRepayment(@Valid @RequestBody CreditCardRepayV2Req req);

    /**
     * 信用卡还款交易结果查询
     */
    @PostMapping(value = "/queryCreditCardRepaymentV2")
    CreditCardRepayV2Resp queryCreditCardRepayment(@Valid @RequestBody CreditCardRepayQueryV2Req req);
}
