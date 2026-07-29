package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.AppPayRefundReq;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.common.req.WechatTransferReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.WechatTransferResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-08-09
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT)
public interface ThirdAppPayFeignClient {

    /**
     * 支付宝退款
     */
    @PostMapping(value = "/appPayRefund")
    PaymentResultResp appPayRefund(@Valid @RequestBody AppPayRefundReq appPayRefundReq);

    /**
     * 支付宝退款查询
     */
    @GetMapping(value = "/syncRefund")
    PaymentResultResp syncRefund(@RequestParam("bizSerial") String bizSerial);

    /**
     * 微信企业支付到零钱
     */
    @PostMapping(value = "/wechat/transfers")
    WechatTransferResp weChatTransfers(@Valid @RequestBody WechatTransferReq wechatTransferReq);

    /**
     * 获取唤醒第三方支付机构sdk参数
     *
     *  todo 待下线，后续迁移到 getAppPayParamsV3 接口
     * @param form
     * @return
     */
    @Deprecated
    @PostMapping(value = "/getAppPayParamsV2")
    Map<String, String> getAppPayParamsV2(@Valid @RequestBody ThirdPayParamsForm form);

    /**
     * 获取 SDk 支付参数
     *
     * @param form
     * @return
     */
    @PostMapping(value = "/getAppPayParamsV3")
    Map<String, String> getAppPayParamsV3(@Valid @RequestBody ThirdPayParamsForm form);

}
