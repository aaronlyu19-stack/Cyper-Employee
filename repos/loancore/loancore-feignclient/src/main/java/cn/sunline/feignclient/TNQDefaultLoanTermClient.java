package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQDefaultLoanTermChangeReqFeign;
import cn.sunline.feignclient.model.tnq.TNQDefaultLoanTermChangeRespFeign;
import cn.sunline.feignclient.model.tnq.TNQDefaultLoanTermReqFeign;
import cn.sunline.feignclient.model.tnq.TNQDefaultLoanTermRespFeign;

@FeignClient(name = "loancore")
public interface TNQDefaultLoanTermClient {
	/**
	 * 默认分期期数修改
	 * @param req
	 * @return
	 */
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqDefaultLoanTermChange", method = RequestMethod.POST)
	public TNQDefaultLoanTermChangeRespFeign tnqDefaultLoanTermChangeGroup(@RequestBody TNQDefaultLoanTermChangeReqFeign req);

	/**
	 * 默认分期期数查询
	 * @param req
	 * @return
	 */
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqDefaultLoanTerm", method = RequestMethod.POST)
	public TNQDefaultLoanTermRespFeign tnqDefaultLoanTermGroup(@RequestBody TNQDefaultLoanTermReqFeign req);
}
