package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.resp.PostLoanAmountQueryResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotBlank;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface PostLoanFeignClient {

    @ApiOperation("贷后金额查询")
    @RequestMapping(value = "/offlineRepayAmount/amountQuery", method = RequestMethod.GET)
    PostLoanAmountQueryResp amountQuery(@Validated @NotBlank(message = "uid不能为空！") @RequestParam("uid") String uid);

}
