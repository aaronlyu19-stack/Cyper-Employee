package cn.sunline;

import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountReq;
import cn.sunline.cls.base.service.api.tfd.proto.CreateAccountResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 开户放款入口类
 */
@Api(value="开户放款入口类")
@RestController
public class AccountController {
	
	private final static String CREATE_ACCOUNT = "tfdCreateAccount";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="开户放款入口类")
	@PostMapping(value = "/tfdCreateAccount", produces = "application/json;charset=UTF-8")
	public CreateAccountResp tfdSetupWithdraw(@RequestBody CreateAccountReq req) {
		return controllerHandler.handler(CREATE_ACCOUNT, req, CreateAccountResp.class);
	}

}
