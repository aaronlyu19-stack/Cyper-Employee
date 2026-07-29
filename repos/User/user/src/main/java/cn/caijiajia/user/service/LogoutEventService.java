package cn.caijiajia.user.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.user.bo.UsrLogoutEventBo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.Session;
import cn.caijiajia.user.mapper.SessionMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 发送退出登录的事件
 * @author : zds
 * @date : 2024/6/13 15:19
 */
@Service
public class LogoutEventService {
	@Autowired
	private EventProducer eventProducer;

	@Autowired
	private SessionMapper sessionMapper;

	@Autowired
	private Configs configs;


	/**
	 * 发送退出登录事件
	 * @param uid 用户uid
	 * @param appName app名称
	 */
	public void sendLogOutEvent(String uid, String appName) {
		// 退出登录事件usr_logout_suc
		Session sessionByUidAndAppName = sessionMapper.findSessionByUidAndAppName(uid, appName);
		if (sessionByUidAndAppName != null) {
			eventProducer.send(StringUtils.defaultString(configs.getTokenEventMap().get("usr_logout_suc"), "usr_logout_suc"), System.currentTimeMillis(), uid,
					UsrLogoutEventBo.builder().uid(uid).appName(appName).sessionId(sessionByUidAndAppName.getSessionId()).logOutAt(new Date()).build()
			);
		}
	}


	/**
	 * 发送退出登录事件
	 * @param uid 用户uid
	 */
	public void sendLogOutEvent(String uid) {
		List<Session> sessionByUid = sessionMapper.findSessionByUid(uid);
		if (!sessionByUid.isEmpty()) {
			sessionByUid.forEach(session -> {
				eventProducer.send(StringUtils.defaultString(configs.getTokenEventMap().get("usr_logout_suc"), "usr_logout_suc"), System.currentTimeMillis(), uid,
						UsrLogoutEventBo.builder().uid(uid).appName(session.getAppName()).sessionId(session.getSessionId()).logOutAt(new Date()).build()
				);
			});
		}
	}
}
