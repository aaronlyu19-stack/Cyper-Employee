package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMAssetTaggingResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/**
 * 资产打标
 */
@Api(value="资产打标接口")
@RestController
public class AssetTaggingContoller {
	
	private final static String tnmAssetTagging = "tnmAssetTagging";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="资产打标")
	@PostMapping(value = "/tnmAssetTagging", produces = "application/json;charset=UTF-8")
	public TNMAssetTaggingResp tnmAssetTaggingGroup(@RequestBody TNMAssetTaggingReq req) {
		return controllerHandler.handler(tnmAssetTagging, req, TNMAssetTaggingResp.class);
	}
}
