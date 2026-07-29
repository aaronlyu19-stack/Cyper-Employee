package cn.sunline;

import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.framework.logcontrol.HttpLogItem;
import cn.sunline.cls.base.facility.aspect.methodlog.MethodLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/**
 * 合同详情查询接口
 * @param req
 * @return
 */
@Api(value="合同详情查询接口")
@RestController
public class ContractContoller {
	
	private final static String tnqContract = "tnqContract";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="合同详情查询接口")
	@PostMapping(value = "/tnqContract", produces = "application/json;charset=UTF-8")
	@MethodLog
	@HttpLogControlConfig(excludesFromAll = {HttpLogItem.responseBody})
	public TNQContractResp tnqContract(@RequestBody TNQContractReq req) {
		return controllerHandler.handler(tnqContract, req, TNQContractResp.class);
	}

}
