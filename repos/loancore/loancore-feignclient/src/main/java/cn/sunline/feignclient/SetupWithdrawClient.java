package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfd.TFDSetupWithdrawReqFeign;
import cn.sunline.feignclient.model.tfd.TFDSetupWithdrawRespFeign;

/**
 * 开户放款
 *
 */
@FeignClient(name = "loancore" )
public interface SetupWithdrawClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tfdSetupWithdraw" , method = RequestMethod.POST)
	public TFDSetupWithdrawRespFeign tfdSetupWithdraw(@RequestBody TFDSetupWithdrawReqFeign req);
}
