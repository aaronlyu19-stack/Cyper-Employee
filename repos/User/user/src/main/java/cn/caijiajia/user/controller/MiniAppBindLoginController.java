package cn.caijiajia.user.controller;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.req.ThirdIdsSaveOrUpdateReq;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.service.ThirdUserLoginService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 小程序绑定登录相关接口
 */
@RestController
public class MiniAppBindLoginController {

	@Autowired
	private ThirdUserLoginService thirdUserLoginService;

	/**
	 * 小程序登录自动绑定
	 * @param req req
	 */
	@PostMapping("/miniAppLoginAutoBindThirdPartyPlatformUser")
	public void miniAppLoginAutoBindThirdPartyPlatformUser(@RequestBody @Valid ThirdIdsSaveOrUpdateReq req){
		if (StringUtils.isBlank(req.getUid())) {
			throw new CjjClientException(422, "必填参数为空");
		}
		// 小程序登录自动绑定
		thirdUserLoginService.miniAppLoginAutoBindThirdPartyPlatformUserForLock(req);
	}

	/**
	 * 根据openid，获取绑定的用户信息
	 * @param openId openId
	 * @return 绑定的用户信息
	 */
	@GetMapping("/getUserInfoByOpenId")
	public UserVo getUserInfoByOpenId(@RequestParam("openId") String openId){
		// 根据openid，获取绑定的用户信息
		return thirdUserLoginService.getUserInfoByOpenId(openId);
	}


}
