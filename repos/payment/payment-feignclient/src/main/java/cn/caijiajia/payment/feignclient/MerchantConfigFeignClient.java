package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.MerchantReq;
import cn.caijiajia.payment.common.resp.MerchantResp;
import cn.caijiajia.payment.common.resp.PageResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_ROOT + "/merchantConfig")
public interface MerchantConfigFeignClient {

    @ApiOperation(value = "商户号配置列表查询")
    @PostMapping(value = "/list")
    PageResp<MerchantResp> getMerchantConfigList(@RequestBody MerchantReq merchantReq);


    @ApiOperation(value = "新增商户号配置")
    @PostMapping(value = "/add")
    void addMerchantConfig(@RequestBody MerchantReq merchantReq);

    @ApiOperation(value = "更新商户号配置")
    @PostMapping(value = "/update")
    void updateMerchantConfig(@RequestBody MerchantReq merchantReq);


    @ApiOperation(value = "获取商户号配置详情")
    @GetMapping(value = "/detail")
    MerchantResp getMerchantConfigDetail(@RequestParam(value = "merchantId") String merchantId, @RequestParam(value = "payChannel") String payChannel);
}
