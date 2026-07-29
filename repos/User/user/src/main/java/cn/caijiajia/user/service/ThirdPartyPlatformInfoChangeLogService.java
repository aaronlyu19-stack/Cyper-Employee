package cn.caijiajia.user.service;

import cn.caijiajia.user.domain.ThirdPartyPlatformInfo;
import cn.caijiajia.user.event.ThirdPartyInfoCreateEvent;
import cn.caijiajia.user.event.ThirdPartyInfoUpdateEvent;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * ThirdPartyPlatformInfoChangeLogService
 */
@Service
public class ThirdPartyPlatformInfoChangeLogService {

	@Autowired
	private ApplicationEventPublisher eventPublisher;

	/**
	 * 发送第三方信息变更日志
	 *
	 * @param info
	 */
	public void sendThirdInfoCreateChangeLog(ThirdPartyPlatformInfo info) {
		ThirdPartyInfoCreateEvent thirdPartyInfoCreateEvent = new ThirdPartyInfoCreateEvent(this);
		BeanUtils.copyProperties(info, thirdPartyInfoCreateEvent);
		eventPublisher.publishEvent(thirdPartyInfoCreateEvent);
	}


	/**
	 * 发送第三方信息变更日志
	 *
	 * @param oldInfo 旧值
	 * @param newInfo 新值
	 */
	public void sendThirdInfoUpdateChangeLog(ThirdPartyPlatformInfo oldInfo, ThirdPartyPlatformInfo newInfo) {
		ThirdPartyInfoUpdateEvent thirdPartyInfoUpdateEvent = new ThirdPartyInfoUpdateEvent(this);
		thirdPartyInfoUpdateEvent.setThirdPartyPlatform(oldInfo.getThirdPartyPlatform());
		thirdPartyInfoUpdateEvent.setAppType(oldInfo.getAppType());
		thirdPartyInfoUpdateEvent.setAppId(oldInfo.getAppId());
		thirdPartyInfoUpdateEvent.setOpenId(oldInfo.getOpenId());
		thirdPartyInfoUpdateEvent.setUnionId(oldInfo.getUnionId());
		thirdPartyInfoUpdateEvent.setNicknameOld(oldInfo.getNickname());
		thirdPartyInfoUpdateEvent.setUserInfoOld(oldInfo.getUserInfo());
		thirdPartyInfoUpdateEvent.setUserSettingOld(oldInfo.getUserSetting());
		thirdPartyInfoUpdateEvent.setNicknameNew(newInfo.getNickname());
		thirdPartyInfoUpdateEvent.setUserInfoNew(newInfo.getUserInfo());
		thirdPartyInfoUpdateEvent.setUserSettingNew(newInfo.getUserSetting());
		eventPublisher.publishEvent(thirdPartyInfoUpdateEvent);
	}


}
