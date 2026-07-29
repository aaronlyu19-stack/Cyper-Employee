package cn.caijiajia.user.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

/**
 * @author : zds
 * @date : 2021/11/6 14:35
 */
@SwitchConf
@Getter
public class SwitchConfig {

	/**
	 * 发送注册事件时，判断是否是api渠道
	 */
	@SwitchElement(name = "user_create_account_is_api")
	private Integer createAccountIsApi = 1;

	/**
	 * 第三方账号迁移，微信公众号空跑开关 读
	 * 0：走老查询逻辑
	 * 1：走新查询逻辑
	 * 2：空跑
	 */
	@SwitchElement(name = "user_third_party_gzh_check")
	private Integer userThirdPartyGzhCheck = 0;

	/**
	 * 第三方账号迁移，微信公众号双写开关
	 * 0：只写老表
	 * 1：只写新表
	 * 2：双写
	 */
	@SwitchElement(name = "user_third_party_gzh_double_writer")
	private Integer userThirdPartyGzhDoubleWriter = 0;



	/**
	 * 第三方账号迁移，app微信登录绑定空跑开关。读
	 * 0：走老查询逻辑
	 * 1：走新查询逻辑
	 * 2：空跑
	 */
	@SwitchElement(name = "user_third_user_app_bind_login_check")
	private Integer userThirdUserAppBindLoginCheck = 0;

	/**
	 * 第三方账号迁移，app微信登录绑定双写开关。
	 * 0：只写老表
	 * 1：只写新表
	 * 2：双写
	 */
	@SwitchElement(name = "user_third_user_app_bind_login_double_writer")
	private Integer userThirdUserAppBindLoginDoubleWriter = 0;





	/**
	 * 三方账号迁移，小程序使用绑定表。读
	 * 0：使用老表。
	 * 2：空跑比对。
	 * 1：使用新表。
	 */
	@SwitchElement(name = "user_third_user_mini_app_bind_switch")
	private Integer userThirdUserMiniAppBindSwitch = 0;


	/**
	 * 三方账号迁移，小程序绑定表双写。
	 * 0：只写老表
	 * 1：只写新表
	 * 2：双写
	 */
	@SwitchElement(name = "user_third_user_mini_app_bind_double_writer")
	private Integer userThirdUserMiniAppBindDoubleWriter = 0;

	/**
	 * 是否对接收到的修改手机号消息进行处理
	 */
	@SwitchElement(name = "user_receive_change_mobile_msg")
	private Integer receiveChangeMobileMsg = 0;

	/**
	 * user对状态进行兼容的开关
	 */
	@SwitchElement(name = "user_compatibility_state_switch")
	private Integer userCompatibilityStateSwitch = 0;

	/**
	 * user表写入normal 状态开关
	 */
	@SwitchElement(name = "user_write_normal_state_switch")
	private Integer userWriteNormalStateSwitch = 0;

	/**
	 * null、NO_PASSWORD 转换成NORMAL开关
	 */
	@SwitchElement(name = "user_null_no_password_to_normal_switch")
	private Integer nullNoPasswordToNormalSwitch = 0;

	/**
	 * 查询历史注销用户开关
	 */
	@SwitchElement(name = "user_query_history_closed_user_switch")
	private Integer queryHistoryClosedUserSwitch = 0;

	/**
	 * 注销后重新注册不返回老uid
	 */
	@SwitchElement(name = "user_re_register_without_old_uid_switch")
	private Integer reRegisterWithoutOldUidSwitch = 0;

	/**
	 * 是否打开注销后重新注册的新策略。
	 */
	@SwitchElement(name = "user_reg_lockout_new_policy_switch")
	private Integer regLockoutNewPolicySwitch = 0;

	/**
	 * 手机号忽略后缀空跑验证开关
	 * 0：开关关闭，保持老逻辑。
	 * 1：空跑中，执行空跑验证逻辑，查询或update执行的是老sql。
	 * 2：空跑结束，使用新查询和新更新逻辑。
	 */
	@SwitchElement(name = "user_mobile_remove_suffix_check_switch")
	private Integer mobileRemoveSuffixCheckSwitch = 0;

	/**
	 * 假注册数据修正时，注销开关是否打开。
	 */
	@SwitchElement(name = "user_data_fix_close_switch")
	private Integer dataFixCloseSwitch = 0;

	/**
	 * 真注册表，根据uid注销开关
	 */
	@SwitchElement(name = "user_close_account_by_uid")
	private Integer closeAccountByUid = 0;


	/**
	 * 迁移微信解绑功能到userauth
	 */
	@SwitchElement(name = "userauth_migrate_wechat_unbind_to_userauth")
	private Integer migrateWechatUnbindToUserauth = 0;
	/**
	 * 注册失败服务端埋点开关
	 */
	@SwitchElement(name = "user_register_error_tracking")
	private Integer registerErrorServerTracking = 1;


	/**
	 * 为了支持personas.user下线可以回滚。
	 * 下线回滚后，如果user_register有数据，那么就应该以user_register的数据为主。(否则会导致数据混乱)
	 * 所以先查询一下。
	 */
	@SwitchElement(name = "user_query_before_register")
	private Integer queryBeforeRegister = 0;

	/**
	 * 读客户中心开关
	 */
	@SwitchElement(name = "user_read_customer")
	private Integer readCustomer = 0;

	/**
	 * 服务端埋点开关
	 */
	@SwitchElement(name = "user_server_tracking")
	private Integer serverTracking = 0;

	/**
	 * 更新用户信息时，验证session
	 */
	@SwitchElement(name = "user_update_user_profile_check_session")
	private Integer updateUserProfileCheckSession = 0;

	/**
	 * open/login接口是否校验用户已经注销
	 */
	@SwitchElement(name = "user_open_login_check_stats")
	private Integer openLoginCheckStats = 0;

	/**
	 * 查询空跑验证
	 */
	@SwitchElement(name = "user_query_registry_kong_pao_check")
	private Integer userQueryRegistryKongPaoCheck = 0;

	/**
	 * personas的老查询接口，走user_registry
	 * 0：默认走personas的老接口
	 * 1：走user_registry表
	 */
	@SwitchElement(name = "user_query_customer_from_user_registry")
	private Integer queryCustomerFromUserRegistry = 0;


	/**
	 * 假注册接口返回 personas 系统的数据
	 */
	@SwitchElement(name = "user_registry_return_personas_user")
	private Integer userRegistryReturnPersonasUser = 1;

	/**
	 * 假注册双写到personas
	 */
	@SwitchElement(name = "user_registry_double_writer_to_personas")
	private Integer userRegistryDoubleWriterToPersonas = 1;

	/**
	 * 注销用户返回登录页
	 */
	@SwitchElement(name = "user_close_user_return_login_page")
	private Integer closeUserReturnLoginPage = 0;

	/**
	 * sessionId用jwt来生成，不再使用uuid的生成方式。
	 */
	@SwitchElement(name = "user_generate_jwt_as_session_id")
	private Integer generateJwtAsSessionId = 0;

	@SwitchElement(name = "user_clear_user_login_record")
	private Integer clearUserLoginRecord = 1;

	@SwitchElement(name = "user_first_login_switch")
	private Integer firstLoginSwitch = 0;

	@SwitchElement(name = "user_longsession_switch")
	private Integer longSessionSwitch = 0;

	@SwitchElement(name = "user_uid_sessionid_not_blank")
	private Integer verifySessionUidSessionidNotBlank = 0;

	/**
	 * 中禾信用户注册双写开关
	 * 0：只走老逻辑
	 * 1：只走新逻辑
	 * 2：双写
	 */
	@SwitchElement(name = "zhxuser_user_register_double_writer")
	private Integer zhxuserUserRegisterDoubleWriter = 0;

	/**
	 * 中禾信用户注册查询开关
	 * 0：走老查询逻辑
	 * 1：走新查询逻辑
	 * 2：空跑
	 */
	@SwitchElement(name = "zhxuser_user_register_query")
	private Integer zhxuserUserRegisterQuery = 0;

	/**
	 * 渠道用户历史数据迁移开关
	 * 0：关闭
	 * 1：开启
	 */
	@SwitchElement(name = "zhxuser_channel_user_migration_switch")
	private Integer channelUserMigrationSwitch = 0;

	/**
	 * 注销用户更新关闭时间任务开关
	 * 0：关闭
	 * 1：开启
	 */
	@SwitchElement(name = "zhxuser_update_closed_user_time_switch")
	private Integer updateClosedUserTimeSwitch = 0;

	/**
	 * 错误用户删除和手机号修正任务开关
	 * 0：关闭
	 * 1：开启
	 */
	@SwitchElement(name = "zhxuser_delete_error_update_mobile_switch")
	private Integer deleteErrorUserAndUpdateMobileSwitch = 0;
}
