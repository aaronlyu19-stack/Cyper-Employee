package cn.sunline;

import cn.sunline.cls.base.service.api.tnq.proto.TNQReturnFlowReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQReturnFlowResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeReq;
import cn.sunline.cls.own.service.api.tfc.refundNotice.proto.TFCReturnNoticeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 退货通知
 *
 */
@Api(value="退货通知")
@RestController
public class ReturnContoller {
	
	private final static String tfcReturnNotice = "tfcReturnNotice";
	private final static String tnqReturnFlow = "tnqReturnFlow";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="退货通知")
	@PostMapping(value = "/tfcReturnNotice", produces = "application/json;charset=UTF-8")
	public TFCReturnNoticeResp TfcRepay(@RequestBody TFCReturnNoticeReq req) {
		return controllerHandler.handler(tfcReturnNotice, req, TFCReturnNoticeResp.class);
	}

	@ApiOperation(value="退货记录查询")
	@PostMapping(value = "/tnqReturnFlow", produces = "application/json;charset=UTF-8")
	public TNQReturnFlowResp tnqReturnFlow(@RequestBody TNQReturnFlowReq req) {
		return controllerHandler.handler(tnqReturnFlow, req, TNQReturnFlowResp.class);
	}

}
