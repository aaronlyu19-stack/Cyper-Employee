package cn.caijiajia.user.consumer;

import cn.caijiajia.user.constants.ThirdInfoChangeLogEnum;
import cn.caijiajia.user.dao.ThirdPartyPlatformInfoChangeLogDao;
import cn.caijiajia.user.domain.ThirdPartyPlatformInfoChangeLog;
import cn.caijiajia.user.event.ThirdPartyInfoUpdateEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 第三方信息更新事件监听
 */
@Component
public class ThirdPartyInfoUpdateEventListener {
	@Autowired
	private ThirdPartyPlatformInfoChangeLogDao thirdPartyPlatformInfoChangeLogDao;

	/**
	 * 第三方信息更新事件监听
	 *
	 * @param event event
	 */
	@EventListener
	public void userBindOpenid(ThirdPartyInfoUpdateEvent event) {
		String changeLogId = UUID.randomUUID().toString();
		List<ThirdPartyPlatformInfoChangeLog> list = new ArrayList<>();

		if (!Objects.equals(event.getNicknameOld(), event.getNicknameNew())) {
			ThirdPartyPlatformInfoChangeLog nickNameLog = new ThirdPartyPlatformInfoChangeLog();
			nickNameLog.setOpenId(event.getOpenId());
			nickNameLog.setChangeLogId(changeLogId);
			nickNameLog.setEvent(ThirdInfoChangeLogEnum.Event.UPDATE.name());
			nickNameLog.setAttrType(ThirdInfoChangeLogEnum.AttrType.NICKNAME.name());
			nickNameLog.setOldValue(event.getNicknameOld());
			nickNameLog.setNewValue(event.getNicknameNew());
			list.add(nickNameLog);
		}

		if (!Objects.equals(event.getUserInfoOld(), event.getUserInfoNew())) {
			ThirdPartyPlatformInfoChangeLog userInfoLog = new ThirdPartyPlatformInfoChangeLog();
			userInfoLog.setOpenId(event.getOpenId());
			userInfoLog.setChangeLogId(changeLogId);
			userInfoLog.setEvent(ThirdInfoChangeLogEnum.Event.UPDATE.name());
			userInfoLog.setAttrType(ThirdInfoChangeLogEnum.AttrType.USERINFO.name());
			userInfoLog.setOldValue(event.getUserInfoOld());
			userInfoLog.setNewValue(event.getUserInfoNew());
			list.add(userInfoLog);
		}

		if (!Objects.equals(event.getUserSettingOld(), event.getUserSettingNew())) {
			ThirdPartyPlatformInfoChangeLog userSettingLog = new ThirdPartyPlatformInfoChangeLog();
			userSettingLog.setOpenId(event.getOpenId());
			userSettingLog.setChangeLogId(changeLogId);
			userSettingLog.setEvent(ThirdInfoChangeLogEnum.Event.UPDATE.name());
			userSettingLog.setAttrType(ThirdInfoChangeLogEnum.AttrType.USERSETTING.name());
			userSettingLog.setOldValue(event.getUserSettingOld());
			userSettingLog.setNewValue(event.getUserSettingNew());
			list.add(userSettingLog);
		}

		if (!list.isEmpty()) {
			thirdPartyPlatformInfoChangeLogDao.batchSave(list);
		}

	}
}
