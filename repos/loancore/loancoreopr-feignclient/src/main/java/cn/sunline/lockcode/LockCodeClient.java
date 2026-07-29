package cn.sunline.lockcode;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignReq.LockCodeReq;
import cn.sunline.feignReq.LockCodeResultResp;

@FeignClient(name = "loancoreopr")
public interface LockCodeClient {
	@ResponseBody
	@RequestMapping(value = "/loancoreopr/termQueryGroup", method = RequestMethod.POST)
	public LockCodeResultResp termQueryGroup(@RequestBody LockCodeReq req);
}
