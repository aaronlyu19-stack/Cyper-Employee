package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 放款支付回调入口类
 */
@Api(value="放款支付回调入口类")
@RestController
public class PpsyncContoller {
	
	private final static String PP_SYNC = "tfbPPSyn";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="放款支付回调入口类")
	@PostMapping(value = "/tfbPPSyn", produces = "application/json;charset=UTF-8")
	public PushResp tfbPPSyn(@RequestBody PushReq req) {
		return controllerHandler.handler(PP_SYNC, req, PushResp.class);
	}

}
