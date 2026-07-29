package cn.caijiajia.user.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.bo.UserOtherDeviceLoginBo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.Session;
import cn.caijiajia.user.mapper.SessionMapper;
import cn.caijiajia.user.utils.parallel.ParameterThreadLocalUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * 异设备登录处理
 * @author : zds
 * @date : 2024/6/14 9:31
 */
@Service
public class UserOtherDeviceLoginService {
	@Autowired
	private EventProducer eventProducer;

	@Autowired
	private SessionMapper sessionMapper;

	@Autowired
	private UserService userService;

	@Autowired
	private Configs configs;

	@Autowired
	private SessionExpireReasonService sessionExpireReasonService;


	/**
	 * 异设备登录处理
	 * @param uid 用户id
	 * @param appName app名称
	 * @param session 新session对象
	 */
	public void userOtherDeviceLogin(String uid, String appName, Session session) {
		Session sessionByUidAndAppName = sessionMapper.findSessionByUidAndAppName(uid, appName);
		if (sessionByUidAndAppName != null && !Objects.equals(sessionByUidAndAppName.getDeviceId(), ParameterThreadLocal.getCjjId())) {
			// 发送异设备事件
			sendEvent(uid, appName, session, sessionByUidAndAppName);
			// 保存session失效原因
			sessionExpireReasonService.differentDeviceLogin(uid, appName, sessionByUidAndAppName);
		}
	}


	/**
	 * 发送到事件平台。
	 * @param uid uid
	 * @param appName appName
	 * @param session session
	 * @param sessionByUidAndAppName sessionByUidAndAppName
	 */
	private void sendEvent(String uid, String appName, Session session, Session sessionByUidAndAppName) {
		String oldDeviceName = StringUtils.defaultIfBlank(userService.getDeviceName(sessionByUidAndAppName.getDeviceId()), configs.getVerifySessionMessageConfig().getDefaultDeviceName());
		String newDeviceName = userService.getDeviceName(session.getDeviceId());
		// 新的设备名称可能为空，因为可能还没采集到。
		if (StringUtils.isBlank(newDeviceName)) {
			newDeviceName = StringUtils.defaultString(ParameterThreadLocalUtils.getBrandName(), configs.getVerifySessionMessageConfig().getDefaultDeviceName());
		}
		eventProducer.send(StringUtils.defaultString(configs.getTokenEventMap().get("usr_lgn_othcjjid"), "usr_lgn_othcjjid"), System.currentTimeMillis(), uid,
				UserOtherDeviceLoginBo.builder().uid(uid).appName(appName).loginAt(new Date())
						// 新设备信息
						.newSessionId(session.getSessionId()).newCjjId(session.getDeviceId()).newDeviceName(newDeviceName)
						// 老设备信息
						.oldSessionId(sessionByUidAndAppName.getSessionId()).oldCjjId(sessionByUidAndAppName.getDeviceId()).oldDeviceName(oldDeviceName)
						.build()
		);
	}


}
