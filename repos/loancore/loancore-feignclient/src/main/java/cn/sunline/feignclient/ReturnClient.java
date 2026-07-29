package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfc.TFCReturnNoticeReqFeign;
import cn.sunline.feignclient.model.tfc.TFCReturnNoticeRespFeign;
/**
 * 退货通知接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore" )
public interface ReturnClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tfcReturnNotice" , method = RequestMethod.POST)
	public TFCReturnNoticeRespFeign tfcReturnNotice(@RequestBody TFCReturnNoticeReqFeign req);
}
