package cn.caijiajia.user.consumer;

import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.UserEventLog;
import cn.caijiajia.user.event.CloseEvent;
import cn.caijiajia.user.mapper.UserEventLogMapper;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.user.service.SessionExpireReasonService;
import cn.caijiajia.user.service.UserChangeLogService;
import cn.caijiajia.user.service.UserCloseEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * 注销事件监听
 */
@Component
public class CloseEventListener {
	@Autowired
	private UserChangeLogService userChangeLogService;
	@Autowired
	private Configs configs;
	@Autowired
	private UserEventsProducer userEventsProducer;
	@Autowired
	private UserCloseEventService userCloseEventService;
	@Autowired
	private SessionExpireReasonService sessionExpireReasonService;
	@Autowired
	private UserEventLogMapper userEventLogMapper;


	@EventListener
	public void userChangeLog(CloseEvent event) {
		userChangeLogService.closeChangeLog(event);
	}

	@EventListener
	public void publishCloseEvent(CloseEvent event) {
		if (Objects.equals(configs.getSendCloseEvent(), 1)) {
			userEventsProducer.closeAccount(event.getUid(), event.getMobile());
		}
	}

	@EventListener
	public void notifyTheGateway(CloseEvent event) {
		// 发出用户注销（关闭）事件通知网关。
		// 和上面的有点不一样，这个事件在删除用户、被修改手机号的场景也要发送。
		userCloseEventService.sendUserCloseEvent(event.getUid());
	}

	@EventListener
	public void sessionExpireReason(CloseEvent event) {
		// 记录session失效原因为”注销“。
		sessionExpireReasonService.userClose(event.getUid());
	}

	@EventListener
	public void userEventLog(CloseEvent event) {
		// 记录注销事件日志
		if (Objects.equals(configs.getUserEventLogSwitch(), 1)) {
			UserEventLog userEventLog = new UserEventLog();
			userEventLog.setUid(event.getUid());
			userEventLog.setMobile(event.getMobile());
			userEventLog.setEvent("CLOSED");
			userEventLog.setEventInfo("{}");
			userEventLog.setEventAt(new Date());
			userEventLogMapper.saveUserEventLog(userEventLog);
		}
	}
}
