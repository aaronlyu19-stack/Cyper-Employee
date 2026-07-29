package cn.caijiajia.user.consumer;

import cn.caijiajia.user.event.UserBindOpenidEvent;
import cn.caijiajia.user.event.UserUnBindOpenidEvent;
import cn.caijiajia.user.service.UserChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 用户绑定、解除绑定openid事件监听
 */
@Component
public class UserBindUnBindOpenidEventListener {
	@Autowired
	private UserChangeLogService userChangeLogService;

	/**
	 * 用户绑定uid事件处理
	 * @param event event
	 */
	@EventListener
	public void userBindOpenid(UserBindOpenidEvent event) {
		// 记录uid绑定openid的changelog
		userChangeLogService.userBindOpenidChangeLog(event);
	}

	/**
	 * 用户基本版uid事件处理
	 * @param event event
	 */
	@EventListener
	public void userUnBindOpenidEvent(UserUnBindOpenidEvent event) {
		// 记录uid解绑openid的changelog
		userChangeLogService.userUnBindOpenidChangeLog(event);
	}
}
