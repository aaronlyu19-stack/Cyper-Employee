package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQContractReqFeign;
import cn.sunline.feignclient.model.tnq.TNQContractRespFeign;
/**
 * 合同详情查询接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore")
public interface ContractClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqContract", method = RequestMethod.POST)
	public TNQContractRespFeign tnqContract(@RequestBody TNQContractReqFeign req);

}
