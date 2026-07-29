package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 贷款入口
 */
@Api(value="贷款入口")
@RestController
public class WithdrawContoller {
	
	private final static String WHTHDRAW = "tfdWithdraw";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="提款提货接口")
	@PostMapping(value = "/tfdWithdraw", produces = "application/json;charset=UTF-8")
	public TFDWithdrawResp tfdWithdraw(@RequestBody TFDWithdrawReq req) {
		return controllerHandler.handler(WHTHDRAW, req, TFDWithdrawResp.class);
	}

}
