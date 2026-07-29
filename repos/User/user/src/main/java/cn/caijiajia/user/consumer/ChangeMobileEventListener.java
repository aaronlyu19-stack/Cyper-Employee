package cn.caijiajia.user.consumer;

import cn.caijiajia.user.event.ChangeMobileEvent;
import cn.caijiajia.user.service.UserChangeLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * 修改手机号事件监听
 */
@Component
public class ChangeMobileEventListener {
	@Autowired
	private UserChangeLogService userChangeLogService;


	@EventListener
	public void userChangeLog(ChangeMobileEvent event) {
		userChangeLogService.changeMobileChangeLog(event);
	}

}
