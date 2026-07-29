package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQTermReqFeign;
import cn.sunline.feignclient.model.tnq.TNQTermRespFeign;
/**
 * 分期明细查询
 * @param req
 * @return
 */
@FeignClient(name = "loancore")
public interface TermClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqTerm", method = RequestMethod.POST)
	public TNQTermRespFeign tnqTerm(@RequestBody TNQTermReqFeign req);

}
