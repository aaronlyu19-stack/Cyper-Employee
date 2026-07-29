package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.bo.SignContractPaymentTransBo;
import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.FetchSuccessTransLogReq;
import cn.caijiajia.payment.common.req.QueryTransLogReq;
import cn.caijiajia.payment.common.req.SignContractAndValidationCardReq;
import cn.caijiajia.payment.common.req.SignLogReq;
import cn.caijiajia.payment.common.resp.FetchSuccessTransLogResp;
import cn.caijiajia.payment.common.resp.PageResp;
import cn.caijiajia.payment.common.resp.SignLogResp;
import cn.caijiajia.payment.common.resp.TransLogListResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2019/10/28 20:33
 * @Description:
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_PAYMENTMGR)
public interface PaymentMgrFeignClient {

    @PostMapping(value = "/fetchSuccessTransLog")
    FetchSuccessTransLogResp fetchSuccessTransLog(@RequestBody @Valid FetchSuccessTransLogReq req);

    @GetMapping(value = "/channelSupportBankNameList")
    List<String> getChannelSupportBankNameList();

    @PostMapping(value = "/getTransLogList")
    TransLogListResp getTransLogList(@RequestBody @Valid QueryTransLogReq req);

    /**
     * 签约验卡交易流水记录列表
     *
     * @param req
     * @return
     * @author wangyifei
     */
    @PostMapping(value = "/signContract/getTransLogList")
    PageResp<SignContractPaymentTransBo> getSignContractTransLogList(@RequestBody @Valid SignContractAndValidationCardReq req);

    /**
     * 签约记录查询
     * @param signLogReq
     * @return
     */
    @PostMapping("/signLog")
    SignLogResp getSignLog(@RequestBody @Valid SignLogReq signLogReq);
}