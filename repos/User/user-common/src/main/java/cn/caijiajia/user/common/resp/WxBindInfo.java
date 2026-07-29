package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * 微信绑定信息
 */
@Data
public class WxBindInfo {
	/**
	 * 平台类型
	 */
	private String thirdPartyPlatform;

	/**
	 * APPID
	 */
	private String appId;

	/**
	 * OPENID
	 */
	private String openId;

	/**
	 * UNIONID
	 */
	private String unionId;

	/**
	 * 绑定时间
	 */
	private Date bindTime;

	/**
	 * 昵称
	 */
	private String nickname;

	/**
	 * 第三方用户信息
	 */
	private String userInfo;

	/**
	 * 第三方设置
	 */
	private String userSetting;

	/**
	 * 是否关注
	 */
	private String subscribe;

	/**
	 * 最后关注时间
	 */
	private Date subscribeTime;
}
