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
public class ErrorCodes {

	public static final int ERR_USER_NOT_EXISTS = 6000;
	public static final int ERR_3RDPARTY_NOT_SUPPORTED = 6002;
	public static final int ERR_3RDPARTY_USER_INFO_PARSE_ERROR = 6003;
	public static final int ERR_VCODE_TYPE_NOT_SUPPORTED = 6005;
	public static final int ERR_MOBILE_IN_USE = 6006;
	public static final int ERR_UID_IS_NULL = 6007;
	public static final int ERR_VERIFY_USER_TOKEN_FAILED = 6008;
	public static final int ERR_VERIFY_TRUST_TOKEN_FAILED = 6009;
	public static final int ERR_NICKNAME_NOT_ALLOWED = 6010;
	public static final int ERR_NOT_A_MOBILE_NUM = 6011;
	public static final int ERR_MOBILE_WITHOUT_PWD_IN_USE = 6012;

	public static final int ERR_LOGINPWD_LOCKED = 6012;
	public static final int ERR_LOGINPWD_TOBE_UNLOCKED = 6013;
	public static final int ERR_TD_CALLBACK_SECRET_NOT_CORRECT = 6014;
	public static final int ERR_VERIFY_USER_DEVICE_FAILED = 6015;
	public static final int ERR_WECHAT_BIND = 6016;

	public static final int ERR_MOBILE_CHANGE_NOT_ALLOWED = 6021;
	public static final int ERR_ACCOUNT_CLOSED = 6022;
    public static final int ERR_ACCOUNT_CANCEL = 6023;

	public static final int ERR_VERIFY_REAL_INFO_FAILED = 6031;

	public static final int ERR_CAPTCHA_LIMITS = 6041;
	public static final int ERR_ENTRANCE_LIMITS = 6042;


	public static final int ERR_CHANGE_MOBILE_AUDITING_CODE = 6043;
	public static final int ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT = 6044;
	public static final int ERR_OLD_APP_VERSION = 6050;

	// 去掉user对push对依赖，下线接口
	public static final int ERR_DEPRECATED_API_CODE = 6051;

	public static final int ERR_USER_NOT_BIND = 6052;

	public static final int ERR_USER_TOKEN_VERIFY = 6053;

	public static final int ERR_USER_USER_BASIC_INFO = 6054;
	public static final int  FILE_UPLOAD_ERROR_CODE= 6053;
	public static final String FILE_UPLOAD_ERROR_MSG = "文件上传失败";

	public static final int  ADD_CLEAN_WECHAT_ERROR_CODE= 6054;
    public static final String ADD_CLEAN_WECHAT_ERROR_MSG = "提交失败";

	public static final int ERR_UNIONID_UID_EMPTY = 6070;
	public static final int ERR_WEIXIN_REGISTER = 6071;
	public static final int ERR_NEW_LOGIN_PROCESS = 6072;
	public static final int ERR_COMMON_ERROR_FOR_SHOW = 6073;
	public static final int ERR_COMMON_REGISTER_TIMES_LIMIT = 6074;
	public static final int VIRTUAL_MOBILE_ERR_CODE = 6075;
	/**
	 * 用户已经被物理删除
	 */
	public static final int ERR_CODE_6077 = 6077;
	/**
	 * 用户状态不支持此操作
	 */
	public static final int USER_STATUS_UN_SUPPORT = 6076;
}
