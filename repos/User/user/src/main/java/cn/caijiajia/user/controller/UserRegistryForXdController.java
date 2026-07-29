package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.ChangeMobileReqForXd;
import cn.caijiajia.user.common.req.CloseReqForXd;
import cn.caijiajia.user.common.req.UserRegistryForXdReq;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.service.UserRegistryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Date;

/**
 * 小贷专用
 * @author : zds
 * @date : 2024/6/19 20:18
 */
@RestController
@Slf4j
public class UserRegistryForXdController {

	@Autowired
	private UserRegistryService userRegistryService;

	/**
	 * 根据uid获取用户注册信息（小贷专用）
	 * @param uid uid
	 * @return 用户注册信息
	 */
	@GetMapping("/getUserRegistryForXD")
	public UserRegistryResp getUserRegistry(@RequestParam("uid") String uid) {
		return userRegistryService.getUserRegistry(uid);
	}

	/**
	 * 根据手机号获取用户注册信息（小贷专用）
	 * @param mobile 手机号
	 * @return 用户注册信息
	 */
	@GetMapping("/getUserRegistryByMobileForXD")
	public UserRegistryResp getUserRegistryByMobileForXD(@RequestParam("mobile") String mobile) {
		return userRegistryService.getUserRegistryByMobile(mobile);
	}

	/**
	 * 小贷需要指定uid的用户注册。（小贷专用）
	 * 如果数据库中存在对应的uid或手机号且不匹配，会抛出异常。
	 * @param userRegistryForXdReq 请求体
	 * @return 响应
	 */
	@PostMapping("/userRegistryForXD")
	public UserRegistryResp userRegistryForXD(@RequestBody @Valid UserRegistryForXdReq userRegistryForXdReq) {
		if (StringUtils.isBlank(userRegistryForXdReq.getUid())) {
			return userRegistryService.userRegistry(userRegistryForXdReq.getMobile(), null, null, null);
		} else {
			return userRegistryService.userRegistryForXD(userRegistryForXdReq.getMobile(), userRegistryForXdReq.getUid(), new Date());
		}
	}


	/**
	 * 小贷修改手机号
	 * @param changeMobileReqForXd changeMobileReqForXd
	 */
	@PostMapping("/changeMobileForXd")
	public void changeMobileForXd(@RequestBody @Valid ChangeMobileReqForXd changeMobileReqForXd){
		userRegistryService.changeMobileForXd(changeMobileReqForXd.getUid(), changeMobileReqForXd.getNewMobile());
	}

	/**
	 * 小贷注销
	 * @param closeReqForXd closeReqForXd
	 */
	@PostMapping("/closeForXd")
	public void closeForXd(@RequestBody @Valid CloseReqForXd closeReqForXd){
		userRegistryService.closeUserByUids(closeReqForXd.getUid());
	}

}
