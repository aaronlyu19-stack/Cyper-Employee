package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tnq.TNQReturnFlowReqFeign;
import cn.sunline.feignclient.model.tnq.TNQReturnFlowRespFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfb.TFBRefundNoticeReqFeign;
import cn.sunline.feignclient.model.tfb.TFBRefundNoticeRespFeign;
/**
 * 退款结果通知
 */
@FeignClient(name = "loancore" )
public interface RefundClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tfbRefundNotice" , method = RequestMethod.POST)
	public TFBRefundNoticeRespFeign tfbRefundNotice(@RequestBody TFBRefundNoticeReqFeign req);

	@ResponseBody
	@RequestMapping(value = "/loancore/tnqReturnFlow" , method = RequestMethod.POST)
	TNQReturnFlowRespFeign tnqReturnFlow(@RequestBody TNQReturnFlowReqFeign req);
}
