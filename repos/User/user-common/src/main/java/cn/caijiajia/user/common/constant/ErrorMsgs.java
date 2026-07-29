/**
 * Caijiajia confidential
 *
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 *
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.common.constant;

/**
 * @author hezhihua
 *
 */
public class ErrorMsgs {

	public static final String ERR_USER_NOT_EXISTS = "该用户不存在";
	public static final String ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT = "用户名或密码不正确";
	public static final String ERR_COMMON_ERROR_FOR_SHOW = "网络异常";
	public static final String ERR_MOBILE_IN_USE = "该手机号已经注册，您可使用该手机号登录";
	public static final String ERR_MOBILE_WITHOUT_PWD_IN_USE = "该手机号无法绑定第三方账号，请使用注册功能绑定手机号";
	public static final String ERR_VERIFY_USER_TOKEN_FAILED = "为保障您的资金安全，请重新登录";
	public static final String ERR_VERIFY_TRUST_TOKEN_FAILED = "验证TrustToken失败";
	public static final String ERR_NICKNAME_NOT_ALLOWED = "该昵称包含违禁词语";
	public static final String ERR_NOT_A_MOBILE_NUM = "请输入正确的手机号";
	public static final String ERR_VERIFY_USER_DEVICE_FAILED = "该设备首次使用，为了确保您的账号安全，需要验证您的联系人信息。";

	public static final String ERR_3RDPARTY_NOT_SUPPORTED = "不支持该第三方账号类型！";
	public static final String ERR_3RDPARTY_USER_INFO_PARSE_ERROR = "解析第三方用户数据时出错";
	public static final String ERR_VCODE_TYPE_NOT_SUPPORTED = "不支持获取该类型的动码";

	public static final String ERR_LOGINPWD_LOCKED = "您的登录密码输入错误次数过多，账号已锁定，将在%d小时内自动解锁";
	public static final String ERR_LOGINPWD_TOBE_UNLOCKED = "你的账号已锁定，请使用手机号和密码登录后解锁";
	public static final String ERR_TD_CALLBACK_SECRET_NOT_CORRECT = "非法请求";

	public static final String ERR_MOBILE_CHANGE_NOT_ALLOWED = "现阶段暂不支持更改手机号";

	public static final String ERR_ACCOUNT_CLOSED = "您的账号已由您主动注销，如需帮助请联系客服！";
	public static final String ERR_ACCOUNT_CANCEL = "当前账户不存在，感谢您的关注与支持";

	public static final String ERR_VERIFY_REAL_INFO_FAILED = "身份信息验证失败，如需帮助请联系客服！";

	public static final String ERR_CAPTCHA_LIMITS = "今天验证次数太多啦～明天再来试吧";

	public static final String ERR_CHANGE_MOBILE_AUDITING_MSG = "您的手机号正在尝试更换手机号，请稍后再试";
	public static final String ERR_OLD_APP_VERSION = "请升级客户端至最新版本";

	public static final String ERR_WECHAT_BIND = "此账号已经绑定过微信";

	// 去掉user对push对依赖，下线接口
	public static final String ERR_DEPRECATED_API_MSG = "The API is not supported.";

	public static final String ERR_USER_NOT_BIND = "该用户未绑定微信";

	public static final String ERR_UNIONID_UID_EMPTY = "unionId,uid至少输入一个";
	public static final String ERR_WEIXIN_REGISTER = "已注册微信账户";
	public static final String ERR_NEW_LOGIN_PROCESS = "为更好的为您服务，请升级最新版APP后使用";
	public static final String ERR_REGISTER_TIMES_LIMIT = "该手机号注册次数超限，请更换号码后重试";
	public static final String VIRTUAL_MOBILE_ERR_MSG = "请输入本人实名的手机号";

	public static final String USER_STATUS_UN_SUPPORT_MSG = "用户状态不支持此操作";
}
