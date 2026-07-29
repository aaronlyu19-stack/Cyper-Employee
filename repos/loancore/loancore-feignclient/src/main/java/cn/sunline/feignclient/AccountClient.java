package cn.sunline.feignclient;

import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 开户
 *
 */
@FeignClient(name = "loancore" )
public interface AccountClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tfdCreateAccount" , method = RequestMethod.POST)
	CreateAccountResp tfdSetupWithdraw(@RequestBody CreateAccountReq req);
}
