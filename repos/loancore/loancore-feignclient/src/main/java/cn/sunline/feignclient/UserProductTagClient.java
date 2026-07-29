package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfb.TFBUserProductTagReqFeign;
import cn.sunline.feignclient.model.tfb.TFBUserProductTagRespFeign;
/**
 * 合同详情查询接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore")
public interface UserProductTagClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tfbUserProductTag", method = RequestMethod.POST)
	public TFBUserProductTagRespFeign tfbUserProductTag(@RequestBody TFBUserProductTagReqFeign req);

}
