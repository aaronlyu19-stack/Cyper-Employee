package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQProductReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/**
 * 产品查询接口
 * @param req
 * @return
 */
@Api(value="产品查询接口")
@RestController
public class ProductContoller {
	
	private final static String tnqProduct = "tnqProduct";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="产品查询接口")
	@PostMapping(value = "/tnqProduct", produces = "application/json;charset=UTF-8")
	public TNQProductResp tnqProductGroup(@RequestBody TNQProductReq req) {
		return controllerHandler.handler(tnqProduct, req, TNQProductResp.class);
	}

}
