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
 * @author Martin
 *
 */
public class UserConstants {

	// 消息中间件相关常数
	public static final String EXCHANGE_ESIGN_CONTRACT = "esign.exchange.sign";
	public static final String EXCHANGE_SIGNUP = "user.exchange.signUp";
	public static final String EXCHANGE_ACTIVATE_DEVICE = "user.exchange.activateDevice";
	public static final String EXCHANGE_FIRST_LOGIN_ON_APP = "user.exchange.firstLoginOnApp";
	public static final String EXCHANGE_WEIXIN_BIND_ACCOUNT = "user.exchange.weixinBindAccount";
	public static final String EXCHANGE_WEIXIN_FOLLOW = "user.exchange.weixinFollowEvent";
	public static final String EXCHANGE_LOGIN_EVENT = "dataanalysis.exchange.loginEvent";
	public static final String EXCHANGE_CREATE_LATTE_USER = "user.exchange.createLatteUser";
	public static final String EXCHANGE_LATTE_LOGIN = "user.exchange.latteLogin";
	public static final String EXCHANGE_CLOSE_ACCOUNT = "user.exchange.closeAccount";
	public static final String EXCHANGE_FILL_DEVICEOAID = "user.exchange.fillDeviceOaid";
	public static final String EXCHANGE_WRONG_PSWD = "user.exchange.wrongPswdToThreshold";
	public static final String EXCHANGE_SIGNUPWITHAPI = "user.exchange.signUpWithApi";
	public static final String EXCHANGE_DOUBLE_WRITE = "user.exchange.userToCustomerMsg";
	public static final String EXCHANGE_USER_CLOSED_LIST = "user.exchange.uploadUserClosedList";
	public static final String EXCHANGE_USER_DATA_MIGRATION_ID = "user.exchange.dataMigrationId";

	public static final String USEREVENT_SIGNUP = "SIGNUP";
	public static final String USEREVENT_FIRST_LOGIN_ON_APP = "FIRST_LOGIN_ON_APP";

	public static final String USEREVENT_REGISTERED_USER_SIGNUP_AGAIN = "REGISTERED_USER_SIGNUP_AGAIN";

	public static final String DEVICE_EMPTY_IDFA = "00000000-0000-0000-0000-000000000000";

	/**
	 * 给messagecenter的trigger
	 */
	public static final String TRIGGER_WRONG_PSWD_TO_THRESHOLD = "user.trigger.wrong.pswd";

	/**
	 * 清除用户微信数据
	 */
	public static final String CLEAN_WECHAT = "CLEAN_WECHAT";
	public static final String ORDER_BY_CREATED_DESC = "created_at desc";
	public static final String CLEAN_WECHAT_TYPE_FILE = "FILE";
	public static final String CLEAN_WECHAT_DATA_PROCESS_KEY = "user_clean_wechat_data";
	public static final String CLEAN_WECHAT_DATA_OPENID = "openid";

	public static final String INSERT = "INSERT";

	public static final String UPDATE = "UPDATE";
	public static final String DELETE = "DELETE";

	/**
	 * 用户注销后再注册逻辑开关-开
	 */
	public static final int USER_CANCEL_RE_REGISTER_SWITCH_ON = 1;

	/**
	 * 用户注销后再注册逻辑开关-关
	 */
	public static final int USER_CANCEL_RE_REGISTER_SWITCH_OFF = 0;
}
