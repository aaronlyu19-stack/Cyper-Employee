package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfb.proto.TFBUserProductTagReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBUserProductTagResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * apr增加客户标签
 */
@Api(value="apr增加客户标签")
@RestController
public class UserProductTagContoller {
	
	private final static String tfbUserProductTag = "tfbUserProductTag";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="保存客户标签")
	@PostMapping(value = "/tfbUserProductTag", produces = "application/json;charset=UTF-8")
	public TFBUserProductTagResp tfbUserProductTag(@RequestBody TFBUserProductTagReq req) {
		return controllerHandler.handler(tfbUserProductTag, req, TFBUserProductTagResp.class);
	}

}
