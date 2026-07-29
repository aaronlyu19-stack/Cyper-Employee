package cn.sunline;

import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import cn.sunline.cls.base.facility.aspect.methodlog.MethodLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQOrderResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/**
 * 订单查询查询接口
 * @param req
 * @return
 */
@Api(value="订单查询查询接口")
@RestController
public class OrderContoller {
	
	private final static String tnqOrder = "tnqOrder";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="订单查询查询接口")
	@PostMapping(value = "/tnqOrder", produces = "application/json;charset=UTF-8")
	@MethodLog
	@HttpLogControlConfig(excludesFromAll = {HttpLogItem.responseBody})
	public TNQOrderResp tnqOrder(@RequestBody TNQOrderReq req) {
		return controllerHandler.handler(tnqOrder, req, TNQOrderResp.class);
	}

}
