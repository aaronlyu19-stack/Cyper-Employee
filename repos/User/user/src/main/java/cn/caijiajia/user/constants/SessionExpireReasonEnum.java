package cn.caijiajia.user.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * session失效原因枚举
 * @author : zds
 * @date : 2024/11/14 13:46
 */
@Getter
@AllArgsConstructor
public enum SessionExpireReasonEnum {
	/**
	 * 异设备登录
	 * */
	APP_LOGIN_FROM_DIFFERENT_DEVICE("1", "异设备登录"),
	/**
	 * 长session过期
	 * */
	LONG_SESSION_EXPIRED("2", "长session过期"),
	/**
	 * 用户注销
	 * */
	USER_LOGOUT("3", "用户注销"),
	/**
	 * 修改手机号
	 * */
	PHONE_NUMBER_CHANGED("4", "修改手机号"),
	/**
	 * 主动退出
	 * */
	USER_INITIATED_LOGOUT("5", "主动退出"),
	/**
	 * 易投诉用户强退
	 * */
	FORCED_LOGOUT_FOR_COMPLAINT_USER("6", "易投诉用户强退"),

	/**
	 * 二次放号释放手机号
	 * */
	RELEASE_MOBILE("7", "二次放号释放手机号");

	private final String expireCode;
	private final String expireInfo;
}
