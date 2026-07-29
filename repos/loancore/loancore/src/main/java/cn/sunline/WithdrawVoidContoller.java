package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidReq;
import cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto.TFCWithdrawVoidResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 退汇
 */
@Api(value="退汇")
@RestController
public class WithdrawVoidContoller {
	
	private final static String tfcWithdrawVoid = "tfcWithdrawVoid";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="退汇")
	@PostMapping(value = "/tfcWithdrawVoid", produces = "application/json;charset=UTF-8")
	public TFCWithdrawVoidResp tfdWithdraw(@RequestBody TFCWithdrawVoidReq req) {
		return controllerHandler.handler(tfcWithdrawVoid, req, TFCWithdrawVoidResp.class);
	}

}
