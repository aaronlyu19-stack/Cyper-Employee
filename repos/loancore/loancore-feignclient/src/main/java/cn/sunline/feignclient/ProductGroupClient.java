package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQProductGroupReqFeign;
import cn.sunline.feignclient.model.tnq.TNQProductGroupRespFeign;
/**
 * 产品组查询接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore" )
public interface ProductGroupClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqProductGroup" , method = RequestMethod.POST)
	public TNQProductGroupRespFeign tnqProductGroup(@RequestBody TNQProductGroupReqFeign req);
	
	

}
