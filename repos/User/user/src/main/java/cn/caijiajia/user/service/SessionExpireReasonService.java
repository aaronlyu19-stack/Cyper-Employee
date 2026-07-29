package cn.caijiajia.user.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.threadlocal.RequestThreadLocal;
import cn.caijiajia.user.constants.SessionExpireReasonEnum;
import cn.caijiajia.user.domain.Session;
import cn.caijiajia.user.domain.SessionExpireReasonLog;
import cn.caijiajia.user.mapper.SessionExpireReasonLogMapper;
import cn.caijiajia.user.mapper.SessionMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * SessionExpireReasonService
 * @author : zds
 * @date : 2024/11/15 9:22
 */
@Service
public class SessionExpireReasonService {
	@Autowired
	private SessionExpireReasonLogMapper sessionExpireReasonLogMapper;
	@Autowired
	private SessionMapper sessionMapper;

	/**
	 * 异设备登录
	 * @param uid uid
	 * @param appName appName
	 * @param sessionByUidAndAppName sessionByUidAndAppName
	 */
	public void differentDeviceLogin(String uid, String appName, Session sessionByUidAndAppName) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
		sessionExpireReasonLog.setCjjId(sessionByUidAndAppName.getDeviceId());
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.APP_LOGIN_FROM_DIFFERENT_DEVICE.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.APP_LOGIN_FROM_DIFFERENT_DEVICE.getExpireInfo());
		sessionExpireReasonLog.setRequestChannel(appName);
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}

	/**
	 * 长Session过期
	 * 注释
	 * @param uid uid
	 * @param appName appName
	 */
	public void longSessionExpire(String uid, String appName) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
//		sessionExpireReasonLog.setOpenId("");
		sessionExpireReasonLog.setCjjId(ParameterThreadLocal.getCjjId());
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.LONG_SESSION_EXPIRED.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.LONG_SESSION_EXPIRED.getExpireInfo());
		sessionExpireReasonLog.setRequestChannel(appName);
		sessionExpireReasonLog.setInnerAppVersion(ParameterThreadLocal.getIv() + "");
		Map<String, String[]> requestParameters = RequestThreadLocal.getRequestParameters();
		if (requestParameters != null) {
			String[] oVs = requestParameters.get("o_v");
			if (oVs != null && oVs.length > 0) {
				sessionExpireReasonLog.setOsVersion(oVs[0]);
			}
		}
		sessionExpireReasonLog.setOsName(ParameterThreadLocal.getOs());
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}


	/**
	 * 用户注销
	 * @param uid uid
	 */
	public void userClose(String uid) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.USER_LOGOUT.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.USER_LOGOUT.getExpireInfo());
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}

	/**
	 * 修改手机号
	 * @param uid uid
	 */
	public void changeMobile(String uid) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.PHONE_NUMBER_CHANGED.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.PHONE_NUMBER_CHANGED.getExpireInfo());
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}

	/**
	 * 二次放号释放手机号
	 * @param uid uid
	 */
	public void releaseMobile(String uid) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.RELEASE_MOBILE.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.RELEASE_MOBILE.getExpireInfo());
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}



	/**
	 * 主动退出
	 * @param uid uid
	 * @param appName appName
	 */
	public void logOut(String uid, String appName) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
//		sessionExpireReasonLog.setOpenId("");
		sessionExpireReasonLog.setCjjId(ParameterThreadLocal.getCjjId());
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.USER_INITIATED_LOGOUT.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.USER_INITIATED_LOGOUT.getExpireInfo());
		sessionExpireReasonLog.setRequestChannel(appName);
		sessionExpireReasonLog.setInnerAppVersion(ParameterThreadLocal.getIv() + "");
		Map<String, String[]> requestParameters = RequestThreadLocal.getRequestParameters();
		if (requestParameters != null) {
			String[] oVs = requestParameters.get("o_v");
			if (oVs != null && oVs.length > 0) {
				sessionExpireReasonLog.setOsVersion(oVs[0]);
			}
		}
		sessionExpireReasonLog.setOsName(ParameterThreadLocal.getOs());
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}

	/**
	 * 强制退出
	 * @param uid uid
	 * @param appName appName
	 */
	public void forcedLogOut(String uid, String appName) {
		SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
		sessionExpireReasonLog.setUid(uid);
		sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.FORCED_LOGOUT_FOR_COMPLAINT_USER.getExpireCode());
		sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.FORCED_LOGOUT_FOR_COMPLAINT_USER.getExpireInfo());
		sessionExpireReasonLog.setRequestChannel(appName);
		sessionExpireReasonLog.setCreatedAt(new Date());
		sessionExpireReasonLog.setUpdatedAt(new Date());
		sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
	}

	/**
	 * 退出所有渠道
	 * @param uid uid
	 */
	public void logOutAll(String uid) {
		String requestChannel = ParameterThreadLocal.getRequestChannel();
		List<Session> sessionByUid = sessionMapper.findSessionByUid(uid);
		if (StringUtils.isBlank(requestChannel)) {
			for (Session session : sessionByUid) {
				forcedLogOut(uid, session.getAppName());
			}
		} else {
			for (Session session : sessionByUid) {
				// 全量退出。版本等字段不能取本次请求的。
				SessionExpireReasonLog sessionExpireReasonLog = new SessionExpireReasonLog();
				sessionExpireReasonLog.setUid(uid);
				//sessionExpireReasonLog.setCjjId(session.getDeviceId());
				sessionExpireReasonLog.setExpireCode(SessionExpireReasonEnum.USER_INITIATED_LOGOUT.getExpireCode());
				sessionExpireReasonLog.setExpireInfo(SessionExpireReasonEnum.USER_INITIATED_LOGOUT.getExpireInfo());
				sessionExpireReasonLog.setRequestChannel(session.getAppName());
				sessionExpireReasonLog.setCreatedAt(new Date());
				sessionExpireReasonLog.setUpdatedAt(new Date());
				sessionExpireReasonLogMapper.insert(sessionExpireReasonLog);
			}
		}
	}


}
