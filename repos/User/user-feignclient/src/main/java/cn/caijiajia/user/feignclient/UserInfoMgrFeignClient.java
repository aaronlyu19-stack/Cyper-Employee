package cn.caijiajia.user.feignclient;

import cn.caijiajia.user.common.constant.ServiceConstant;
import cn.caijiajia.user.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UserInfoMgrFeignClient
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface UserInfoMgrFeignClient {
	/**
	 * 根据openid查询历史上或当前绑定过的uid
	 *
	 * @param openid openid
	 * @return 历史上或当前绑定过的uid
	 */
	@GetMapping("mgr/openIdAssociatedUids")
	List<String> queryOpenIdAssociatedUids(@RequestParam("openid") String openid);

	/**
	 * 根据unionid查询历史上或当前绑定过的uid
	 *
	 * @param unionid unionid
	 * @return 历史上或当前绑定过的uid
	 */
	@GetMapping("/mgr/queryUnionIdAssociatedUids")
	List<String> queryUnionIdAssociatedUids(@RequestParam("unionid") String unionid);

	/**
	 * 根据uid列表，查询用户列表信息。
	 *
	 * @param uids uids
	 * @return 用户信息
	 */
	@PostMapping("/mgr/queryUserListInfoByUids")
	List<UserInfoResp> queryUserListInfoByUids(@RequestBody List<String> uids);

	/**
	 * 根据UID查询用户明细
	 *
	 * @param uid 用户ID
	 * @return UserDetailResp 用户详情响应结果
	 */
	@GetMapping("/mgr/getUserDetail")
	UserDetailInfo getUserDetail(@RequestParam("uid") String uid);

	/**
	 * 根据uid获取各个渠道的首登记录
	 *
	 * @param uid uid
	 * @return 各个渠道的首登记录列表
	 */
	@GetMapping("/mgr/firstLoginByChannel")
	List<UserLoginRecordResp> firstLoginByChannel(@RequestParam("uid") String uid);

	/**
	 * 根据uid获取最近的登录记录
	 *
	 * @param uid uid
	 * @return 最近的登录记录
	 */
	@GetMapping("/mgr/lastLoginRecord")
	UserLoginRecordResp lastLoginRecord(@RequestParam("uid") String uid);

	/**
	 * 根据uid查询session列表
	 *
	 * @param uid uid
	 * @return SessionInfoResp
	 */
	@GetMapping("/queryUserSessionList")
	List<SessionInfoResp> queryUserSessionList(@RequestParam("uid") String uid);

	/**
	 * 根据uid查询用户微信绑定信息。
	 *
	 * @param uid     uid
	 * @param appType app类型。
	 * @return 微信绑定信息。
	 */
	@GetMapping("/queryWxBindInfoByUid")
	List<WxBindInfo> queryWxBindInfoByUid(@RequestParam("uid") String uid, @RequestParam("appType") String appType);

	/**
	 * 检查用户是否已被删除
	 *
	 * @param uid 用户ID
	 * @return boolean 用户是否已被删除
	 */
	@GetMapping("/mgr/isUserDeleted")
	boolean isUserDeleted(@RequestParam("uid") String uid);

	/**
	 * 根据uid获取用户信息
	 *
	 * @param uid uid
	 * @return 用户信息
	 */
	@RequestMapping(value = "/mgr/getUserInfoByUid", method = RequestMethod.GET)
	UserVo getUserInfoByUid(@RequestParam("uid") String uid);
}