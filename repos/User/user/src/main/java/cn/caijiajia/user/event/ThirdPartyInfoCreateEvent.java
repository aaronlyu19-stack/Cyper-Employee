package cn.caijiajia.user.event;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

/**
 * 第三方信息创建事件
 */
@Getter
@Setter
@ToString
public class ThirdPartyInfoCreateEvent extends ApplicationEvent {
	private String thirdPartyPlatform;

	private String appType;

	private String appId;

	private String openId;

	private String unionId;

	private String uid;

	private String nickname;

	private String userInfo;

	private String userSetting;

	/**
	 * 构造方法
	 *
	 * @param source source
	 */
	public ThirdPartyInfoCreateEvent(Object source) {
		super(source);
	}
}
