package cn.caijiajia.user.controller.mgr;

import cn.caijiajia.user.common.resp.*;
import cn.caijiajia.user.service.mgr.UserInfoMgrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户中心查询
 */
@RestController
public class UserInfoMgrController {

	@Autowired
	private UserInfoMgrService userInfoMgrService;

	/**
	 * 根据openid查询历史上或当前绑定过的uid
	 *
	 * @param openid openid
	 * @return 历史上或当前绑定过的uid
	 */
	@GetMapping("/mgr/openIdAssociatedUids")
	public List<String> queryOpenIdAssociatedUids(@RequestParam("openid") String openid) {
		return userInfoMgrService.queryOpenIdAssociatedUids(openid);
	}

	/**
	 * 根据unionid查询历史上或当前绑定过的uid
	 *
	 * @param unionid unionid
	 * @return 历史上或当前绑定过的uid
	 */
	@GetMapping("/mgr/queryUnionIdAssociatedUids")
	public List<String> queryUnionIdAssociatedUids(@RequestParam("unionid") String unionid) {
		return userInfoMgrService.queryUnionIdAssociatedUids(unionid);
	}

	/**
	 * 根据uid列表，查询用户列表信息。
	 *
	 * @param uids uids
	 * @return 用户信息
	 */
	@PostMapping("/mgr/queryUserListInfoByUids")
	public List<UserInfoResp> queryUserListInfoByUids(@RequestBody List<String> uids) {
		return userInfoMgrService.queryUserListInfoByUids(uids);
	}


	/**
	 * 根据UID查询用户明细
	 *
	 * @param uid 用户ID
	 * @return UserDetailResp 用户详情响应结果
	 */
	@GetMapping("/mgr/getUserDetail")
	public UserDetailInfo getUserDetail(@RequestParam("uid") String uid) {
		return userInfoMgrService.getUserDetail(uid);
	}


	/**
	 * 根据uid获取各个渠道的首登记录
	 * @param uid uid
	 * @return 各个渠道的首登记录列表
	 */
	@GetMapping("/mgr/firstLoginByChannel")
	public List<UserLoginRecordResp> firstLoginByChannel(@RequestParam("uid") String uid){
		return userInfoMgrService.firstLoginByChannel(uid);
	}


	/**
	 * 根据uid获取最近的登录记录
	 * @param uid uid
	 * @return 最近的登录记录
	 */
	@GetMapping("/mgr/lastLoginRecord")
	public UserLoginRecordResp lastLoginRecord(@RequestParam("uid") String uid){
		return userInfoMgrService.lastLoginRecord(uid);
	}

	/**
	 * 根据uid查询session列表
	 * @param uid uid
	 * @return SessionInfoResp
	 */
	@GetMapping("/queryUserSessionList")
	public List<SessionInfoResp> queryUserSessionList(@RequestParam("uid") String uid){
		return userInfoMgrService.queryUserSessionList(uid);
	}

	/**
	 * 根据uid查询用户微信绑定信息。
	 *
	 * @param uid     uid
	 * @param appType app类型。
	 * @return 微信绑定信息。
	 */
	@GetMapping("/queryWxBindInfoByUid")
	public List<WxBindInfo> queryWxBindInfoByUid(@RequestParam("uid") String uid, @RequestParam("appType") String appType) {
		return userInfoMgrService.queryWxBindInfoByUid(uid, appType);
	}


	/**
	 * 检查用户是否已被删除
	 *
	 * @param uid 用户ID
	 * @return boolean 用户是否已被删除
	 */
	@GetMapping("/mgr/isUserDeleted")
	public boolean isUserDeleted(@RequestParam("uid") String uid) {
		return userInfoMgrService.isUserDeleted(uid);
	}

	/**
	 * 根据uid获取用户信息
	 * @param uid uid
	 * @return 用户信息
	 */
	@RequestMapping(value = "/mgr/getUserInfoByUid", method = RequestMethod.GET)
	public UserVo getUserInfoByUid(@RequestParam("uid") String uid) {
		return userInfoMgrService.getUserInfoByUid(uid);
	}

}