package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfd.TFDWithdrawReqFeign;
import cn.sunline.feignclient.model.tfd.TFDWithdrawRespFeign;

/**
 * 提款接口入口
 *
 */
@FeignClient(name = "loancore" )
public interface WithdrawClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tfdWithdraw" , method = RequestMethod.POST)
	public TFDWithdrawRespFeign tfdWithdraw(@RequestBody TFDWithdrawReqFeign req);
}
