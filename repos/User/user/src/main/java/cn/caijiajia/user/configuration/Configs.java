/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.user.bo.UserBasicInfoCacheConfig;
import cn.caijiajia.user.bo.VerifySessionMessageConfig;
import cn.caijiajia.user.bo.WhiteListAccountConfig;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.common.resp.PushMessageManageConfigResp;
import cn.caijiajia.user.constants.CommonConstants;
import lombok.Getter;

import java.util.*;

/**
 * @author Elliott
 */
@AppConf
public class Configs {


    /**
     * 保存 IP 开关
     */
    @Getter
    @ConfElement(name = "ip_aggr_save_config")
    private Integer ipAggrSaveConfig = 1;


    /**
     * 数据迁移速率调整
     */
    @Getter
    @ConfElement(name = "user_data_migration_rate_map")
    private Map<String, Integer> dataMigrationRateMap = new HashMap<>();

    /**
     * 注销后重新注册白名单
     */
    @Getter
    @ConfElement(name = "user_re_register_white_list")
    private List<String> reRegisterWhiteList = new ArrayList<>();

    /**
     * 手机号移除后缀
     */
    @Getter
    @ConfElement(name = "user_mobile_remove_suffix")
    private Integer mobileRemoveSuffix = 0;


    /**
     * 需要修复假注册表数据的id
     */
    @Getter
    @ConfElement(name = "user_data_fix_ids")
    private String dataFixIds ;

    /**
     * 这些手机号，不需要做新逻辑check
     */
    @Getter
    @ConfElement(name = "user_user_new_logic_no_check_mobile")
    private List<String> userNewLogicNoCheckMobile = new ArrayList<>();

    /**
     * 注销后注册限制配置（第一次注销后3天不能再注册，第二次注销后90天不能再注册）
     */
    @Getter
    @ConfElement(name = "user_reg_lockout_policy")
    private Map<String, Integer> regLockoutPolicy = new HashMap<>();

    {
        regLockoutPolicy.put("1", 3);
        regLockoutPolicy.put("2", 90);
        regLockoutPolicy.put("other", 90);
    }

    /**
     * mobile hash 表添加id字段，如果系统有问题紧急处理备案。
     */
    @Getter
    @ConfElement(name = "user_mobile_hash_add_id_rollback")
    private Integer mobileHashAddIdRollback = 0;

    /**
     * 是否开启用户状态转换
     */
    @Getter
    @ConfElement(name = "${config.application.name}_status_convert")
    private Integer userStatusConvert = 0;

    /**
     * 移动端手机号后2位灰度
     */
    @Getter
    @ConfElement(name = "user_mobile_end_with")
    private List<String> mobileEndWith = new ArrayList<>();


    /**
     * 消息接收管理配置
     */
    @Getter
    @ConfElement(name = "push_message_manage_config")
    private PushMessageManageConfigResp pushMessageManageConfig = new PushMessageManageConfigResp();
    /**
     * 特征事件迁移，新事件code
     */
    @Getter
    @ConfElement(name = "stats_feature_migration_event_code_map")
    private Map<String, String> featureMigrationEventCodeMap = new HashMap<>();

    /**
     * 配合老客户中心下线
     */
    @Getter
    @ConfElement(name = "user_old_custome_offline")
    private Integer oldCustomeOffline = 0;

    /**
     * 用户注册，转发给user
     */
    @Getter
    @ConfElement(name = "user_registry_forward_to_user")
    private Integer registryForwardToUser = 0;


    /**
     * 客服系统验证session特殊处理（临时方案，后面要关掉）
     */
    @Getter
    @ConfElement(name = "user_custom_system_verify_session")
    private Integer customSystemVerifySession = 0;

    /**
     * weixin/getSession接口，需要判断用户注销状态
     */
    @Getter
    @ConfElement(name = "user_wei_xin_get_session_check_user_close")
    private Integer weiXinGetSessionCheckUserClose = 0;

    /**
     * jwtSession的限制长度，避免落数据库失败。
     */
    @Getter
    @ConfElement(name = "user_jwt_session_size_limit")
    private Integer jwtSessionSizeLimit = 2000;

    /**
     * 支持网关token校验的事件，的code映射。
     */
    @Getter
    @ConfElement(name = "user_token_event_map")
    private Map<String, String> tokenEventMap = new HashMap<>();

    /**
     * api渠道进件信息隔离、绑卡信息隔离、设备信息隔离的汇总配置
     */
    @Getter
    @ConfElement(name = "personas_api_channel_list_config")
    private Map<String, Map<String, String>> apiChannelListConfig = new HashMap<>();

    @Getter
    @ConfElement(name = "user_candidate_avatar_list")
    private List<Map<String, String>> candidateAvatarList = new ArrayList<>();

    @Getter
    @ConfElement(name = "user_send_close_event")
    private Integer sendCloseEvent = 0;

    @Getter
    @ConfElement(name = "user_avatar_user_config")
    private AvatarUserConfig avatarUserConfig = new AvatarUserConfig();

    @Getter
    @ConfElement(name = "user_events_migration")
    private Integer eventsMigration = 0;


    @Getter
    @ConfElement(name = "user_chang_mobile_to_contact_service")
    private Integer changMobileToContactService = 0;


    @Getter
    @ConfElement(name = "user_not_api_map")
    private Map<String, String> notApi = new HashMap<>();
    {
        notApi.put("hb", "hb");
        notApi.put("hbzc", "hbzc");
        notApi.put("hb_11", "hb_11");
        notApi.put("hbapplyx", "hbapplyx");
        notApi.put("hb_9", "hb_9");
        notApi.put("weapp", "weapp");
        notApi.put("hb_3", "hb_3");
        notApi.put("hb_ds", "hb_ds");
        notApi.put("hbsq", "hbsq");
        notApi.put("hbmgm", "hbmgm");
        notApi.put("hb_10", "hb_10");
        notApi.put("hb_1", "hb_1");
        notApi.put("hb_4", "hb_4");
        notApi.put("hb1", "hb1");
        notApi.put("hb_5", "hb_5");

        notApi.put("hb_pay", "hb_pay");
        notApi.put("hb_cash", "hb_cash");
    }

    @Getter
    @ConfElement(name = "user_esign_scene_map")
    private Map<String, String> esignSceneMap = new HashMap<>();
    {
        esignSceneMap.put("fingerprint", "ACCOUNT_SAFE_FINGER_PAY");
        esignSceneMap.put("face", "ACCOUNT_SAFE_FACE_PAY");
    }

    @Getter
    @ConfElement(name = "user_esign_enable")
    private Integer esignEnable = 0;

    @Getter
    @ConfElement(name = "user_first_channel_convert")
    private Map<String, String> firstChannelConvert = new HashMap<>();

    /**
     * 用户注销名单code
     */
    @Getter
    @ConfElement(name = "user_closed_list_config_code")
    private String userClosedListConfigCode;

    /**
     * 号码服务，增量开始时间
     */
    @Getter
    @ConfElement(name = "user_contact_increment_time")
    private String contactIncrementTime = "2029-01-01 00:00:00";

    @Getter
    @ConfElement(name = "user_permanent_session_enable")
    private Integer permanentSessionEnable = 0;

    @Getter
    @ConfElement(name = "user_permanent_session")
    private String permanentSession;

    @Getter
    @ConfElement(name = "user_br_pay_contract_template_code_map")
    private Map<String, String> userBrPayContractTemplateCodeMap = new HashMap<>();

    @ConfElement(name = "user_token_pwd")
    private String userTokenPwd;

    @ConfElement(name = "user_token_pwd_kms_switch")
    @Getter
    private Integer userTokenPwdKmsSwitch;

    @ConfElement(name = "user_trust_token_pwd")
    private String trustTokenPwd;

    @ConfElement(name = "user_session_timeout")
    private Integer sessionTimeout;

    @ConfElement(name = "user_shortsession_timeout")
    private Integer shortSessionTimeout = 1440;

    @ConfElement(name = "user_longsession_timeout")
    private Integer longSessionTimeout = 43200;

    @ConfElement(name = "user_longsession_inner_app_version")
    private Map<String, Integer> longSessionInnerAppVersion = new HashMap<>();

    @ConfElement(name = "user_token_timeout_days")
    private Double userTokenTimeoutDays;

    @ConfElement(name = "verify_user_token_timeout")
    private Integer verifyUserTokenTimeout;

    @ConfElement(name = "verify_trust_token_timeout")
    private Integer verifyTrustTokenTimeout;

    @ConfElement(name = "user_sensitive_words_max_length")
    private Integer sensitiveWordsMaxLength = CommonConstants.USER_SENSITIVE_WORDS_MAX_LENGTH;

    @ConfElement(name = "comment_default_nickname_prefix")
    private String defaultNicknamePrefix = "用户";

    @ConfElement(name = "user_verify_sign_flag")
    private Integer verifySignFlag;

    @ConfElement(name = "user_error_mobile_in_use")
    private Map<String, Object> errorMobileInUse = new HashMap();

    @ConfElement(name = "securityservice_login_pwd_error_unlock_hours")
    private Integer loginPwdErrorUnlockHours;

    @ConfElement(name = "user_trust_device_switch")
    private Integer trustDeviceSwitch = CommonConstants.USER_TRUST_DEVICE_SWITCH;

    @ConfElement(name = "user_idfa_check_daily_limits")
    private Integer idfaCheckDailyLimits = CommonConstants.USER_IDFA_CHECK_DAILY_LIMITS;

    @ConfElement(name = "user_mobile_check_daily_limits")
    private Integer mobileCheckDailyLimits = CommonConstants.USER_MOBILE_CHECK_DAILY_LIMITS;

    @ConfElement(name = "user_captcha_within_seconds_for_multi_input")
    private Integer captchaWithinSecondsForMultiInput = CommonConstants.USER_CAPTCHA_WITHIN_SECONDS_FOR_MULTI_INPUT;

    @ConfElement(name = "user_captcha_limits_daily")
    private Integer captchaLimitsDaily = CommonConstants.USER_CAPTCHA_LIMITS_DAILY;

    @ConfElement(name = "x_mobile_regex")
    private String mobileRegex = "^(0|86|17951)?(13[0-9]|15[012356789]|166|17[0-9]|18[0-9]|14[57]|19[89])[0-9]{8}$";

    @ConfElement(name = "x_email_regex")
    @Getter
    private String emailRegex = "^\\s*\\w+(?:\\.{0,1}[\\w-]+)*@[a-zA-Z0-9]+(?:[-.][a-zA-Z0-9]+)*\\.[a-zA-Z]+\\s*$";

    @ConfElement(name = "clientface_limit_json")
    private Map<String, Object> limitJson;

    @ConfElement(name = "user_mobile_verify_mock")
    private Integer mobileVerifyMock = CommonConstants.USER_MOBILE_VERIFY_MOCK;

    @ConfElement(name = "user_basic_info_cache_config")
    private UserBasicInfoCacheConfig userBasicInfoCacheConfig;

    @ConfElement(name = "user_api_call_version_config")
    @Getter
    private ApiCallClientVersionConfigBo apiCallClientVersionConfigBo = new ApiCallClientVersionConfigBo();

    @ConfElement(name = "user_hb_app_weixin_id")
    @Getter
    private String hbAppWeixinId;

    @ConfElement(name = "user_weixin_internalAppId_map")
    @Getter
    private Map<String, String> internalAppIdMap;

    @ConfElement(name = "user_hb_public_account_weixin_id")
    @Getter
    private String hbPublicAccountWeixinId;

    @ConfElement(name = "user_device_check_whitelist")
    @Getter
    private List<String> deviceCheckWhitelist;

    @ConfElement(name = "user_userloan_dependency_switch")
    @Getter
    private Integer userloanDependency = CommonConstants.USER_USERLOAN_DEPENDENCY_SWITCH;

    @ConfElement(name = "user_uid_white_list_for_device_verify")
    @Getter
    private List<String> uidWhiteListForDeviceVerify;

    /**
     * 新登陆流程校验开关
     */
    @ConfElement(name = "user_new_login_check_switch")
    @Getter
    private Integer newLoginCheckSwitch = 0;


    /**
     * 新openId获取开关
     */
    @ConfElement(name = "user_new_get_open_id_conf")
    @Getter
    private Integer newGetOpenId= 0;

    /**
     * 新APP走老登陆流程，区分版本号开关
     */
    @ConfElement(name = "user_new_login_old_process_switch")
    @Getter
    private Integer userNewLoginOldProcessSwitch = 0;

    /**
     * 登录错误多少次后通知用户
     */
    @ConfElement(name = "user_wrong_pswd_noti_times")
    @Getter
    private Integer wrongPswdNotiTimes = 3;

    /**
     * 客户中心生成uid开关
     */
    @ConfElement(name = "user_customer_generate_uid_switch")
    @Getter
    private Integer customerGenerateUidSwitch = 0;

    @ConfElement(name = "user_user_to_customer_switch")
    @Getter
    private Integer userToCustomerSwitch = 0;

    @ConfElement(name = "user_cancel_re_register_switch")
    @Getter
    private Integer userCancelReRegisterSwitch = UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_OFF;

    @ConfElement(name = "user_login_androidId_check_switch")
    @Getter
    private Integer loginAndroidIdCheckSwitch = 0;

    @ConfElement(name = "user_union_login_channel")
    @Getter
    private List<String> unionLoginChannels = Collections.singletonList("hb");

    @ConfElement(name = "user_union_login")
    @Getter
    private Integer unionLogin = 0;

    @ConfElement(name = "user_channel_name_map")
    @Getter
    private Map<String, String> channelNameMap = new HashMap<>();


    @ConfElement(name = "user_whitelist_account_config")
    @Getter
    private WhiteListAccountConfig whiteListAccountConfig = new WhiteListAccountConfig();

    /**
     * 虚拟手机号开关
     */
    @ConfElement(name = "user_virtual_mobile_switch")
    @Getter
    private Integer virtualMobileSwitch = 0;

    /**
     * 生成uid方式
     */
    @ConfElement(name = "user_generate_uid_way")
    @Getter
    private Integer generateUidWay = 2;

    /**
     * APP梆梆安全键盘密码机制，客户端版本号
     */
    @ConfElement(name = "userauth_bangcle_security_keyboard_app_version")
    private Integer bangcleSecurityKeyboardAppVersion = 1050801;

    /**
     * 密码相关服务迁移到passplus开关
     */
    @ConfElement(name = "user_pwd_service_move_passplus_swith")
    private Integer pwdServiceMovePassplusSwitch = 1;

    /**
     * 事件日志开关
     */
    @ConfElement(name = "user_user_event_log_switch")
    @Getter
    private Integer userEventLogSwitch = 0;

    /**
     * 移除lanshan数据库
     */
    @ConfElement(name = "user_remove_lanshan_switch")
    @Getter
    private Integer removeLanshanSwitch = 1;

    /**
     * 异设备登录session配置
     */
    @ConfElement(name = "user_verify_session_message_config")
    @Getter
    private VerifySessionMessageConfig verifySessionMessageConfig = new VerifySessionMessageConfig();

    @Getter
    @ConfElement(name = "user_oss_config")
    private Map<String, String> ossConfig = new HashMap<>();

    @Getter
    @ConfElement(name = "user_xd_oss_config")
    private Map<String, String> xdOssConfig = new HashMap<>();


    @Getter
    @ConfElement(name = "user_first_login_at_switch")
    private Integer firstLoginAtSwitch = 0;

    @Getter
    @ConfElement(name = "xduser_auto_created_at_disabled")
    private Integer xdUserAutoCreatedAtDisabled = 0;

    public Integer getBangcleSecurityKeyboardAppVersion() {
        return bangcleSecurityKeyboardAppVersion;
    }

    public void setBangcleSecurityKeyboardAppVersion(Integer bangcleSecurityKeyboardAppVersion) {
        this.bangcleSecurityKeyboardAppVersion = bangcleSecurityKeyboardAppVersion;
    }

    public Integer getPwdServiceMovePassplusSwitch() {
        return pwdServiceMovePassplusSwitch;
    }

    public void setPwdServiceMovePassplusSwitch(Integer pwdServiceMovePassplusSwitch) {
        this.pwdServiceMovePassplusSwitch = pwdServiceMovePassplusSwitch;
    }

    /**
     * 刷新session开关
     */
    @Getter
    @ConfElement(name = "user_refresh_session_update_time_switch")
    private Integer refreshSessionUpdateTimeSwitch = 1;

    public Map<String, Object> getLimitJson() {
        return limitJson;
    }

    public Integer getVerifySignFlag() {
        return verifySignFlag;
    }

    public String getUserTokenPwd() {
        return userTokenPwd;
    }

    public String getTrustTokenPwd() {
        return trustTokenPwd;
    }

    public Integer getSessionTimeout() {
        return sessionTimeout;
    }

    public Double getUserTokenTimeoutDays() {
        return userTokenTimeoutDays;
    }

    public Integer getVerifyUserTokenTimeout() {
        return verifyUserTokenTimeout;
    }

    public Integer getVerifyTrustTokenTimeout() {
        return verifyTrustTokenTimeout;
    }

    public Integer getSensitiveWordsMaxLength() {
        return sensitiveWordsMaxLength;
    }

    public String getDefaultNicknamePrefix() {
        return defaultNicknamePrefix;
    }

    public Map<String, Object> getErrorMobileInUse() {
        return  errorMobileInUse;
    }

    public Integer getLoginPwdErrorUnlockHours() {
        return loginPwdErrorUnlockHours;
    }

    public Integer getTrustDeviceSwitch() {
        return trustDeviceSwitch;
    }

    public Integer getIdfaCheckDailyLimits() {
        return idfaCheckDailyLimits;
    }

    public Integer getMobileCheckDailyLimits() {
        return mobileCheckDailyLimits;
    }

    public Integer getCaptchaWithinSecondsForMultiInput() {
        return captchaWithinSecondsForMultiInput;
    }

    public Integer getCaptchaLimitsDaily() {
        return captchaLimitsDaily;
    }

    public String getMobileRegex() {
        return mobileRegex;
    }

    public Integer getMobileVerifyMock() {
        return mobileVerifyMock;
    }

    public UserBasicInfoCacheConfig getUserBasicInfoCacheConfig() {
        return userBasicInfoCacheConfig;
    }

    public Map<String,Integer> getLongSessionInnerAppVersion() {
        return longSessionInnerAppVersion;
    }

    public void setLongSessionInnerAppVersion(Map<String,Integer> longSessionInnerAppVersion) {
        this.longSessionInnerAppVersion = longSessionInnerAppVersion;
    }

    public Integer getShortSessionTimeout() {
        return shortSessionTimeout;
    }

    public void setShortSessionTimeout(Integer shortSessionTimeout) {
        this.shortSessionTimeout = shortSessionTimeout;
    }

    public Integer getLongSessionTimeout() {
        return longSessionTimeout;
    }

    public void setLongSessionTimeout(Integer longSessionTimeout) {
        this.longSessionTimeout = longSessionTimeout;
    }
}
