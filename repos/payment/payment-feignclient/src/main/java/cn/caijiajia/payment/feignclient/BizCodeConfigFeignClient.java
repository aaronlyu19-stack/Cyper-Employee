package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.BizCodeReq;
import cn.caijiajia.payment.common.resp.BizCodeResp;
import cn.caijiajia.payment.common.resp.PageResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT + "/bizcode")
public interface BizCodeConfigFeignClient {

    @ApiOperation(value = "支付策略配置列表查询")
    @PostMapping(value = "/list")
    PageResp<BizCodeResp> getBizCodeConfigList(@RequestBody BizCodeReq bizCodeReq);


    @ApiOperation(value = "新增支付策略配置")
    @PostMapping(value = "/add")
    void addBizCodeConfig(@RequestBody BizCodeReq bizCodeReq);


    @ApiOperation(value = "更新支付策略配置")
    @PostMapping(value = "/update")
    void updateBizCodeConfig(@RequestBody BizCodeReq bizCodeReq);


    @ApiOperation(value = "获取支付策略配置详情")
    @GetMapping(value = "/detail")
    BizCodeResp getBizCodeConfigDetail(@RequestParam(value = "bizCode")String bizCode);

}
