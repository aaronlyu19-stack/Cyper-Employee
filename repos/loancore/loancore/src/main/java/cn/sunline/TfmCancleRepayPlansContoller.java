package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCancelRepayPlansResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/*
还款解锁分期
 */
@Api(value="还款解锁分期")
@RestController
public class TfmCancleRepayPlansContoller {
	
	private final static String TfmCancleRepayplans = "tfmCancelRepayPlans";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="还款解锁分期")
	@PostMapping(value = "/tfmCancelRepayPlans", produces = "application/json;charset=UTF-8")
	public TFMCancelRepayPlansResp TfcRepay(@RequestBody TFMCancelRepayPlansReq req) {
		return controllerHandler.handler(TfmCancleRepayplans, req, TFMCancelRepayPlansResp.class);
	}

}
