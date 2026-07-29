package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQProductGroupReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductGroupResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/**
 * 产品组查询接口
 * @param req
 * @return
 */
@Api(value="产品组查询接口")
@RestController
public class ProductGroupContoller {
	
	private final static String tnqProductGroup = "tnqProductGroup";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="产品组查询接口")
	@PostMapping(value = "/tnqProductGroup", produces = "application/json;charset=UTF-8")
	public TNQProductGroupResp tnqProductGroup(@RequestBody TNQProductGroupReq req) {
		return controllerHandler.handler(tnqProductGroup, req, TNQProductGroupResp.class);
	}

}
