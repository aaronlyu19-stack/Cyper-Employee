package cn.caijiajia.user.consumer;

import cn.caijiajia.user.constants.ThirdInfoChangeLogEnum;
import cn.caijiajia.user.dao.ThirdPartyPlatformInfoChangeLogDao;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfoChangeLog;
import cn.caijiajia.user.event.ThirdPartyInfoCreateEvent;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 第三方信息创建事件监听
 */
@Component
public class ThirdPartyInfoCreateEventListener {

	@Autowired
	private ThirdPartyPlatformInfoChangeLogDao thirdPartyPlatformInfoChangeLogDao;

	/**
	 * 第三方信息创建事件监听
	 *
	 * @param event event
	 */
	@EventListener
	public void userBindOpenid(ThirdPartyInfoCreateEvent event) {
		String changeLogId = UUID.randomUUID().toString();

		List<ThirdPartyPlatformInfoChangeLog> list = new ArrayList<>();

		if (StringUtils.isNotBlank(event.getNickname())) {
			ThirdPartyPlatformInfoChangeLog nickNameLog = new ThirdPartyPlatformInfoChangeLog();
			nickNameLog.setOpenId(event.getOpenId());
			nickNameLog.setChangeLogId(changeLogId);
			nickNameLog.setEvent(ThirdInfoChangeLogEnum.Event.CREATE.name());
			nickNameLog.setAttrType(ThirdInfoChangeLogEnum.AttrType.NICKNAME.name());
			nickNameLog.setOldValue(null);
			nickNameLog.setNewValue(event.getNickname());
			list.add(nickNameLog);
		}

		if (StringUtils.isNotBlank(event.getUserInfo())) {
			ThirdPartyPlatformInfoChangeLog userInfoLog = new ThirdPartyPlatformInfoChangeLog();
			userInfoLog.setOpenId(event.getOpenId());
			userInfoLog.setChangeLogId(changeLogId);
			userInfoLog.setEvent(ThirdInfoChangeLogEnum.Event.CREATE.name());
			userInfoLog.setAttrType(ThirdInfoChangeLogEnum.AttrType.USERINFO.name());
			userInfoLog.setOldValue(null);
			userInfoLog.setNewValue(event.getUserInfo());
			list.add(userInfoLog);
		}

		if (StringUtils.isNotBlank(event.getUserSetting())) {
			ThirdPartyPlatformInfoChangeLog userSettingLog = new ThirdPartyPlatformInfoChangeLog();
			userSettingLog.setOpenId(event.getOpenId());
			userSettingLog.setChangeLogId(changeLogId);
			userSettingLog.setEvent(ThirdInfoChangeLogEnum.Event.CREATE.name());
			userSettingLog.setAttrType(ThirdInfoChangeLogEnum.AttrType.USERSETTING.name());
			userSettingLog.setOldValue(null);
			userSettingLog.setNewValue(event.getUserSetting());
			list.add(userSettingLog);
		}

		if (!list.isEmpty()) {
			thirdPartyPlatformInfoChangeLogDao.batchSave(list);
		}
	}
}
