package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQRepayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQRepayResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 还款日账查询
 */
@Api(value="还款日账查询")
@RestController
public class TNQRepayContoller {
	
	private final static String tnqRepay = "tnqRepay";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="还款日账查询")
	@PostMapping(value = "/tnqRepay", produces = "application/json;charset=UTF-8")
	public TNQRepayResp TfcRepay(@RequestBody TNQRepayReq req) {
		return controllerHandler.handler(tnqRepay, req, TNQRepayResp.class);
	}

}
