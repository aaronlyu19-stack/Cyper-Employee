package cn.caijiajia.user.service;

import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.constants.UserAttrTypeEnum;
import cn.caijiajia.user.constants.UserEventEnum;
import cn.caijiajia.user.dao.UserChangeLogDao;
import cn.caijiajia.user.domain.UserChangeLog;
import cn.caijiajia.user.event.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 记录用户信息变更流水
 */
@Service
public class UserChangeLogService {

	@Autowired
	private UserChangeLogDao userChangeLogDao;

	/**
	 * 记录uid绑定openid的changelog
	 * @param event event
	 */
	public void userBindOpenidChangeLog(UserBindOpenidEvent event) {
		UserChangeLog userBindOpenidChangeLog = new UserChangeLog();
		userBindOpenidChangeLog.setUid(event.getUid());
		userBindOpenidChangeLog.setChangeLogId(UUID.randomUUID().toString());
		userBindOpenidChangeLog.setBizSerialNo(event.getBizSerialNo());
		userBindOpenidChangeLog.setUserEvent(UserEventEnum.bindOpenid.name());
		userBindOpenidChangeLog.setAttrType(UserAttrTypeEnum.openid.name());
		userBindOpenidChangeLog.setOldValue(null);
		userBindOpenidChangeLog.setNewValue(event.getOpenId());
		userChangeLogDao.save(userBindOpenidChangeLog);
	}

	/**
	 * 记录uid解绑openid的changelog
	 * @param event event
	 */
	public void userUnBindOpenidChangeLog(UserUnBindOpenidEvent event) {
		UserChangeLog userUnBindOpenidChangeLog = new UserChangeLog();
		userUnBindOpenidChangeLog.setUid(event.getUid());
		userUnBindOpenidChangeLog.setChangeLogId(UUID.randomUUID().toString());
		userUnBindOpenidChangeLog.setBizSerialNo(event.getBizSerialNo());
		userUnBindOpenidChangeLog.setUserEvent(UserEventEnum.unBindOpenid.name());
		userUnBindOpenidChangeLog.setAttrType(UserAttrTypeEnum.openid.name());
		userUnBindOpenidChangeLog.setOldValue(event.getOpenId());
		userUnBindOpenidChangeLog.setNewValue(null);
		userChangeLogDao.save(userUnBindOpenidChangeLog);
	}


	/**
	 * 用户注册信息变更
	 *
	 * @param event 用户注册事件
	 */
	public void registerChangeLog(RegisterEvent event) {
		String changeLogId = UUID.randomUUID().toString();
		// 记录手机号changeLog
		UserChangeLog userMobileChangeLog = new UserChangeLog();
		userMobileChangeLog.setUid(event.getUid());
		userMobileChangeLog.setChangeLogId(changeLogId);
		userMobileChangeLog.setBizSerialNo(event.getBizSerialNo());
		userMobileChangeLog.setUserEvent(UserEventEnum.registerEvent.name());
		userMobileChangeLog.setAttrType(UserAttrTypeEnum.mobile.name());
		userMobileChangeLog.setOldValue(null);
		userMobileChangeLog.setNewValue(event.getMobile());
		userChangeLogDao.save(userMobileChangeLog);

		// 记录状态变更流水
		UserChangeLog userStatusChangeLog = new UserChangeLog();
		userStatusChangeLog.setUid(event.getUid());
		userStatusChangeLog.setChangeLogId(changeLogId);
		userStatusChangeLog.setBizSerialNo(event.getBizSerialNo());
		userStatusChangeLog.setUserEvent(UserEventEnum.registerEvent.name());
		userStatusChangeLog.setAttrType(UserAttrTypeEnum.status.name());
		userStatusChangeLog.setOldValue(null);
		userStatusChangeLog.setNewValue(Meta.Status.NORMAL.name());
		userChangeLogDao.save(userStatusChangeLog);

	}

	/**
	 * 用户注销信息变更
	 *
	 * @param event 注销事件
	 */
	public void closeChangeLog(CloseEvent event) {
		String changeLogId = UUID.randomUUID().toString();
		// 记录状态变更流水
		UserChangeLog userStatusChangeLog = new UserChangeLog();
		userStatusChangeLog.setUid(event.getUid());
		userStatusChangeLog.setChangeLogId(changeLogId);
		userStatusChangeLog.setBizSerialNo(event.getBizSerialNo());
		userStatusChangeLog.setUserEvent(UserEventEnum.closeEvent.name());
		userStatusChangeLog.setAttrType(UserAttrTypeEnum.status.name());
		userStatusChangeLog.setOldValue(event.getOldStatus());
		userStatusChangeLog.setNewValue(Meta.Status.CLOSED.name());
		userChangeLogDao.save(userStatusChangeLog);
	}

	/**
	 * 用户修改手机号信息变更
	 *
	 * @param event 修改手机号事件
	 */
	public void changeMobileChangeLog(ChangeMobileEvent event) {
		String changeLogId = UUID.randomUUID().toString();
		// 记录手机号changeLog
		UserChangeLog userMobileChangeLog = new UserChangeLog();
		userMobileChangeLog.setUid(event.getUid());
		userMobileChangeLog.setChangeLogId(changeLogId);
		userMobileChangeLog.setBizSerialNo(event.getBizSerialNo());
		userMobileChangeLog.setUserEvent(UserEventEnum.changeMobileEvent.name());
		userMobileChangeLog.setAttrType(UserAttrTypeEnum.mobile.name());
		userMobileChangeLog.setOldValue(event.getOldMobile());
		userMobileChangeLog.setNewValue(event.getNewMobile());
		userChangeLogDao.save(userMobileChangeLog);

		if (StringUtils.isNotBlank(event.getNewMobileOldUid())) {
			// 记录状态变更流水
			UserChangeLog userStatusChangeLog = new UserChangeLog();
			userStatusChangeLog.setUid(event.getNewMobileOldUid());
			userStatusChangeLog.setChangeLogId(changeLogId);
			userStatusChangeLog.setBizSerialNo(event.getBizSerialNo());
			userStatusChangeLog.setUserEvent(UserEventEnum.changeMobileEvent.name());
			userStatusChangeLog.setAttrType(UserAttrTypeEnum.status.name());
			userStatusChangeLog.setOldValue(event.getNewMobileOldStatus());
			userStatusChangeLog.setNewValue(event.getNewMobileNewStatus());
			userChangeLogDao.save(userStatusChangeLog);
		}
	}

}
