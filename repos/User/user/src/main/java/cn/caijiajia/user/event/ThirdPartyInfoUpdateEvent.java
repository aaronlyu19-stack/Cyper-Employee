package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

/**
 * 第三方信息更新事件
 */
@Getter
@Setter
@ToString
public class ThirdPartyInfoUpdateEvent extends ApplicationEvent {

	private String thirdPartyPlatform;

	private String appType;

	private String appId;

	private String openId;

	private String unionId;

	// 以上都是不会变更的信息。

	private String nicknameOld;

	private String userInfoOld;

	private String userSettingOld;

	private String nicknameNew;

	private String userInfoNew;

	private String userSettingNew;

	/**
	 * 构造方法
	 *
	 * @param source source
	 */
	public ThirdPartyInfoUpdateEvent(Object source) {
		super(source);
	}
}
