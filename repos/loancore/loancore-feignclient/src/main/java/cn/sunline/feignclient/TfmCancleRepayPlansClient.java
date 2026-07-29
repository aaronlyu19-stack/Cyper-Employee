package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMCancelRepayPlansRespFeign;

@FeignClient(name = "loancore" )
public interface TfmCancleRepayPlansClient {
	/*
	还款解锁分期
 	*/
	@ResponseBody
	@RequestMapping(value = "/loancore/tfmCancelRepayPlans" , method = RequestMethod.POST)
	public TFMCancelRepayPlansRespFeign tfmCancelRepayPlans(@RequestBody TFMCancelRepayPlansReqFeign req);
}
