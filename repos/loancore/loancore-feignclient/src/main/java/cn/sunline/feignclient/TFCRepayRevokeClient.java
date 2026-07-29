package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfc.TFCRepayRevokeReqFeign;
import cn.sunline.feignclient.model.tfc.TFCRepayRevokeRespFeign;

/**
 * 还款撤销
 */
@FeignClient(name = "loancore")
public interface TFCRepayRevokeClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tfcRepayRevoke", method = RequestMethod.POST)
	public TFCRepayRevokeRespFeign tfcRepayRevoke(@RequestBody TFCRepayRevokeReqFeign req);

}
