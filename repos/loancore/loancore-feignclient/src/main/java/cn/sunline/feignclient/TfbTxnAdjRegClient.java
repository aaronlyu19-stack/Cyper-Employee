package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfb.TFBTxnAdjRegReqFeign;
import cn.sunline.feignclient.model.tfb.TFBTxnAdjRegRespFeign;

/**
 * 调账接口
 * @param req
 * @return
 */
@FeignClient(name = "loancore")
public interface TfbTxnAdjRegClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tfbTxnAdjReg", method = RequestMethod.POST)
	public TFBTxnAdjRegRespFeign tfbTxnAdjReg(@RequestBody TFBTxnAdjRegReqFeign req);

}
