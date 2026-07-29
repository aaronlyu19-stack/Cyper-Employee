package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfm.TFCWithdrawVoidReqFeign;
import cn.sunline.feignclient.model.tfm.TFCWithdrawVoidRespFeign;
/**
 * 退汇
 */
@FeignClient(name = "loancore" )
public interface TFCWithdrawVoidClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tfcWithdrawVoid" , method = RequestMethod.POST)
	public TFCWithdrawVoidRespFeign tfcWithdrawVoid(@RequestBody TFCWithdrawVoidReqFeign req);
}
