package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseCheckResult;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * 客户注销feignclient
 *
 * @author 陈敬轩
 * @date 2025/7/30 2:43 PM
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerOperationFeignClient {


    @GetMapping("/operation/close-check/{uid}")
    @ApiOperation("客户注销校验接口")
    ResponseData<CustomerCloseCheckResult> checkCloseCustomer(@PathVariable("uid") String uid);


    @PostMapping("/operation/close/{uid}")
    @ApiOperation("客户注销执行接口")
    ResponseData<CustomerCloseResp> closeCustomer(@PathVariable("uid") String uid);

}
