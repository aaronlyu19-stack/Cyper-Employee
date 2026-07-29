package cn.caijiajia.user.feignclient;

import cn.caijiajia.user.common.channeluser.req.ChannelChangeMobileReq;
import cn.caijiajia.user.common.channeluser.req.ChannelCloseReq;
import cn.caijiajia.user.common.channeluser.req.ChannelUserRegistryReq;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * 渠道用户feignClient
 */
@FeignClient(value = "${feign.user.name:xduser}", path = "/" + "${feign.user.name:xduser}")
public interface ChannelUserFeignClient {
	/**
	 * 渠道用户注册
	 *
	 * @param req 注册请求
	 * @return 用户信息
	 */
	@PostMapping("/channelUser/userRegistry")
	ChannelUserResp userRegistry(@RequestBody @Valid ChannelUserRegistryReq req);

	/**
	 * 根据UID和渠道查询用户
	 *
	 * @param uid     用户ID
	 * @param channel 渠道
	 * @return 用户信息
	 */
	@GetMapping("/channelUser/getUserByUidAndChannel")
	ChannelUserResp getUserByUidAndChannel(@RequestParam("uid") String uid, @RequestParam("channel") String channel);

	/**
	 * 根据手机号和渠道查询用户
	 *
	 * @param mobile  手机号
	 * @param channel 渠道
	 * @return 用户信息
	 */
	@GetMapping("/channelUser/getUserByMobileAndChannel")
	ChannelUserResp getUserByMobileAndChannel(@RequestParam("mobile") String mobile, @RequestParam("channel") String channel);

	/**
	 * 根据UID查询用户列表(所有渠道)
	 *
	 * @param uid 用户ID
	 * @return 用户信息列表
	 */
	@GetMapping("/channelUser/getUserByUid")
	List<ChannelUserResp> getUserByUid(@RequestParam("uid") String uid);

	/**
	 * 修改手机号
	 *
	 * @param req 修改手机号请求
	 */
	@PostMapping("/channelUser/changeMobile")
	void changeMobile(@RequestBody @Valid ChannelChangeMobileReq req);

	/**
	 * 注销用户
	 *
	 * @param req 注销请求
	 */
	@PostMapping("/channelUser/close")
	void close(@RequestBody @Valid ChannelCloseReq req);
}
