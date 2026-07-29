package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeReq;
import cn.sunline.cls.own.service.api.tfc.revoke.proto.TFCRepayRevokeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 还款撤销
 */
@Api(value="还款撤销")
@RestController
public class TFCRepayRevokeContoller {
	
	private final static String tfcRepayRevoke = "tfcRepayRevoke";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="还款撤销")
	@PostMapping(value = "/tfcRepayRevoke", produces = "application/json;charset=UTF-8")
	public TFCRepayRevokeResp TfcRepay(@RequestBody TFCRepayRevokeReq req) {
		return controllerHandler.handler(tfcRepayRevoke, req, TFCRepayRevokeResp.class);
	}

}
