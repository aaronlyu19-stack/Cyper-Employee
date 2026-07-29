package cn.caijiajia.user.feignDelegate;

import cn.caijiajia.user.common.resp.CustomerInfoResp;
import cn.caijiajia.user.common.resp.UserDelRsp;
import cn.caijiajia.user.common.resp.UserResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * personas的
 * @author : zds
 * @date : 2024/6/20 13:55
 */
@FeignClient(
		name = "personas",
		path = "/personas"
)
public interface PersonasFeignDelegator {
	/**
	 * 用户注册，但是不双写到user
	 * @param var1 mobile
	 * @return 用户注册结果
	 */
	@RequestMapping(
			value = {"/registerNotWriterToUser"},
			method = {RequestMethod.POST}
	)
	CustomerInfoResp registerNotWriterToUser(@RequestParam("mobile") String var1);

	/**
	 * 根据id查询用户信息
	 * @param id id
	 * @return 用户信息
	 */
	@GetMapping("/getUserById")
	UserResp getUserById(@RequestParam("id") Long id);

	/**
	 * 查询所有删除用户信息
	 * @return 所有删除用户信息
	 */
	@GetMapping("/getALLUserDel")
	List<UserDelRsp> getALLUserDel();
}
