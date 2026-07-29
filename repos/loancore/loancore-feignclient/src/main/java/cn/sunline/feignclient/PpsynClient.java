package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.yer.PushReqFeign;
import cn.sunline.feignclient.model.yer.PushRespFeign;
/**
 * 放款支付回调入口类
 */
@FeignClient(name = "loancore")
public interface PpsynClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tfbPPSyn", method = RequestMethod.POST)
	public PushRespFeign tfbPPSyn(@RequestBody PushReqFeign req);

}
