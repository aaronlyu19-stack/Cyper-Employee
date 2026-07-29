package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 调账接口
 */
@Api(value="调账接口")
@RestController
public class TfbTxnAdjRegContoller {
	
	private final static String tfbTxnAdjReg = "tfbTxnAdjReg";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="调账接口")
	@PostMapping(value = "/tfbTxnAdjReg", produces = "application/json;charset=UTF-8")
	public TFBTxnAdjRegResp TfcRepay(@RequestBody TFBTxnAdjRegReq req) {
		return controllerHandler.handler(tfbTxnAdjReg, req, TFBTxnAdjRegResp.class);
	}

}
