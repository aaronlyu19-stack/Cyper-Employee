package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.RecommendSwitchReq;
import cn.caijiajia.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 个性化推荐
 */
@RestController
@Slf4j
public class RecommendController {

	@Autowired
	private UserService userService;

	/**
	 * 打开推荐位开关
	 *
	 * @param req req
	 * @return 响应
	 */
	@PostMapping("/recommend/switch")
	public void recommendSwitch(@Valid @RequestBody RecommendSwitchReq req) {
		userService.updateUserRecommendSwitch(req.getUid(), req.getOn() ? "ON" : "OFF");
	}

	/**
	 * 获取推荐位开关的值
	 *
	 * @param uid uid
	 * @return 推荐开关的值 ON:打开|OFF:关闭
	 */
	@GetMapping("/get/recommend/switch")
	public String getRecommendSwitch(@RequestParam("uid") String uid) {
		return userService.getUserRecommendSwitch(uid);
	}

}