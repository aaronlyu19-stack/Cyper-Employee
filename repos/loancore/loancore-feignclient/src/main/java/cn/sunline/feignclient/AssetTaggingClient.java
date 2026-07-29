package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tnm.TNMAssetTaggingReqFeign;
import cn.sunline.feignclient.model.tnm.TNMAssetTaggingRespFeign;
/**
 * 资产打标
 */
@FeignClient(name = "loancore" )
public interface AssetTaggingClient {
	
	@ResponseBody
	@RequestMapping(value = "/loancore/tnmAssetTagging" , method = RequestMethod.POST)
	public TNMAssetTaggingRespFeign tnmAssetTaggingGroup(@RequestBody TNMAssetTaggingReqFeign req);
}
