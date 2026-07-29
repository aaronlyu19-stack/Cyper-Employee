package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;

/**
 * 订单查询查询接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore")
public interface OrderClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqOrder", method = RequestMethod.POST)
	public TNQOrderRespFeign tnqOrder(@RequestBody TNQOrderReqFeign req);

}
