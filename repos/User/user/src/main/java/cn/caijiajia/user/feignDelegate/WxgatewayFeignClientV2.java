package cn.caijiajia.user.feignDelegate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.util.Map;

/**
 * @author : zds
 * @date : 2023/12/4 15:31
 */
@FeignClient(
		name = "wxgateway",
		path = "/wxgateway"
)
public interface WxgatewayFeignClientV2 {
	@RequestMapping(value = "/admin-api/weapps/{appId}/weusers/{openId}", method = RequestMethod.GET)
	Map<String, Object> showUser(@PathVariable("appId") String appId, @PathVariable("openId")  String openId);
}
