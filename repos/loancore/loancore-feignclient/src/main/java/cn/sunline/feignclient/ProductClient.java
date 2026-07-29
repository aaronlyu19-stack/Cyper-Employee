package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnq.TNQProductReqFeign;
import cn.sunline.feignclient.model.tnq.TNQProductRespFeign;
/**
 * 产品查询接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore")
public interface ProductClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqProduct", method = RequestMethod.POST)
	public TNQProductRespFeign tnqProduct(@RequestBody TNQProductReqFeign req);

}
