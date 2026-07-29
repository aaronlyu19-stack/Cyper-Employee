package cn.caijiajia.channelcore.integration.http.feign.payment;

import cn.caijiajia.payment.common.req.DoValidationCardReq;
import cn.caijiajia.payment.common.req.NeedValidationCardReq;
import cn.caijiajia.payment.common.req.PreValidationCardReq;
import cn.caijiajia.payment.common.req.ValidationReq;
import cn.caijiajia.payment.common.resp.ContractValidationResp;
import cn.caijiajia.payment.common.resp.NeedValidationCardResp;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;


@FeignClient(name="payment", path="/payment")
public interface PaymentFeignClient {

    @RequestMapping(value = "/cardValidation", method = RequestMethod.POST)
    void cardValidation(@RequestBody Map<String, Object> params);

    @RequestMapping(value = "/bankName", method = RequestMethod.GET)
    Map<String, String> bankName(@RequestParam("cardBin") String cardBin, @RequestParam("cardType") String cardType);

    /**
     * 验卡接口,不抛出异常.
     * @param req
     */
    @RequestMapping(value = "/cardValidationNotException", method = RequestMethod.POST)
    ValidationResultResp cardValidationNotException(@Valid @RequestBody ValidationReq req);

    @RequestMapping(value = "/preValidationCard", method = RequestMethod.POST)
    ContractValidationResp preValidationCard(@Valid @RequestBody PreValidationCardReq preValidationCardReq);

    @RequestMapping(value = "/v2/preValidationCard", method = RequestMethod.POST)
    ContractValidationResp preValidationCardV2(@Valid @RequestBody PreValidationCardReq preValidationCardReq);

    @RequestMapping(value = "/doValidationCard", method = RequestMethod.POST)
    ContractValidationResp doValidationCard(@Valid @RequestBody DoValidationCardReq doValidationCardReq);


    @RequestMapping(value = "/queryIsValidationCard/{uid}", method = RequestMethod.POST)
    List<NeedValidationCardResp> queryIsValidationCard(@PathVariable("uid") String uid, @Valid @RequestBody  List<NeedValidationCardReq> needValidationCardReqs);


}
