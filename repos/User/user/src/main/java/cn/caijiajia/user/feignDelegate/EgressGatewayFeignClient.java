package cn.caijiajia.user.feignDelegate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * @author : zds
 * @date : 2023/4/9 下午 5:07
 */
@FeignClient(value = "egressgateway",path = "/egress_user_avatar")
public interface EgressGatewayFeignClient {
	@GetMapping("/{avatarId}")
	byte[] get(@PathVariable("avatarId") String avatarId);
}