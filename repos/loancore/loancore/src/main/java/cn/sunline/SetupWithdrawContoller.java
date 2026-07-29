package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 开户放款入口类
 */
@Api(value="开户放款入口类")
@RestController
public class SetupWithdrawContoller {
	
	private final static String SETUP_WHTHDRAW = "tfdSetupWithdraw";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="开户放款入口类")
	@PostMapping(value = "/tfdSetupWithdraw", produces = "application/json;charset=UTF-8")
	public TFDSetupWithdrawResp tfdSetupWithdraw(@RequestBody TFDSetupWithdrawReq req) {
		return controllerHandler.handler(SETUP_WHTHDRAW, req, TFDSetupWithdrawResp.class);
	}

}
