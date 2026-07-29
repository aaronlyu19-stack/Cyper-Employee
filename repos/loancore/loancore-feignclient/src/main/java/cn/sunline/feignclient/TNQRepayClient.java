package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQRepayReqFeign;
import cn.sunline.feignclient.model.tnq.TNQRepayRespFeign;

/**
 * 还款入账查询
 */
@FeignClient(name = "loancore")
public interface TNQRepayClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqRepay", method = RequestMethod.POST)
	public TNQRepayRespFeign tnqRepay(@RequestBody TNQRepayReqFeign req);

}
