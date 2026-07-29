/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.service.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.payment.common.configuration.PayMgrCorporateMerchPayConfig;
import cn.caijiajia.payment.common.configuration.entity.AllinPayRepayLimit;
import cn.caijiajia.payment.common.configuration.entity.AsyncHandleExecutorParamConfig;
import cn.caijiajia.payment.common.configuration.entity.BaiFuBaoConfigBo;
import cn.caijiajia.payment.common.configuration.entity.BankForDeductBaseConfig;
import cn.caijiajia.payment.common.configuration.entity.BatchMerchPayConfig;
import cn.caijiajia.payment.common.configuration.entity.ChannelCallBackInfoConfig;
import cn.caijiajia.payment.common.configuration.entity.ChannelConfigOptimize;
import cn.caijiajia.payment.common.configuration.entity.ChannelPollingConfig;
import cn.caijiajia.payment.common.configuration.entity.ChannelRouterConfig;
import cn.caijiajia.payment.common.configuration.entity.CmbcMerchPayLimitConfig;
import cn.caijiajia.payment.common.configuration.entity.CreditCardRepayMarketingBalanceAlertConfig;
import cn.caijiajia.payment.common.configuration.entity.FuiouRepayLimit;
import cn.caijiajia.payment.common.configuration.entity.InnerCorporateMerchPayConfig;
import cn.caijiajia.payment.common.configuration.entity.MerchTransSerialMapBo;
import cn.caijiajia.payment.common.configuration.entity.NotFullWithholdConfig;
import cn.caijiajia.payment.common.configuration.entity.ObtainDateExpressionBo;
import cn.caijiajia.payment.common.configuration.entity.PayChannelBaseConfig;
import cn.caijiajia.payment.common.configuration.entity.PayChannelBaseUrlConfig;
import cn.caijiajia.payment.common.configuration.entity.PayGwBaseConfig;
import cn.caijiajia.payment.common.configuration.entity.PayMonitorInfoConfig;
import cn.caijiajia.payment.common.configuration.entity.PaymentAllinpayTradeStatus;
import cn.caijiajia.payment.common.configuration.entity.PaymentCMBCPayInfoVo;
import cn.caijiajia.payment.common.configuration.entity.RateLimitConfig;
import cn.caijiajia.payment.common.configuration.entity.RespMessageMappingHBCodeConfig;
import cn.caijiajia.payment.common.configuration.entity.SearchLogReturnMsgKeyword;
import cn.caijiajia.payment.common.configuration.entity.ThreadPoolParamConfig;
import cn.caijiajia.payment.common.configuration.entity.WeChatConfig;
import cn.caijiajia.payment.common.configuration.entity.WeChatPayLimitConfig;
import cn.caijiajia.payment.common.configuration.entity.WeChatRefundLimitConfig;
import cn.caijiajia.payment.service.configuration.bo.CreditCardRepayChannelConfig;
import cn.caijiajia.payment.service.configuration.bo.MerchPayLimitConfig;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchWithUidGrayConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author z04680
 */
@AppConf
@Getter
public class Configs {

    @ConfElement(name = "payment_biz_type_info")
    private Map<String, Map<String, String>> bizTypeInfo;

    @ConfElement(name = "loan_delegator_timeout")
    private Map<String, Integer> delegatorTimeout;

    @ConfElement(name = "payment_chinapay_merchpay_trans_result_codes")
    private Map<String, String> chinaPayMerchPayTransResultCodes;

    @ConfElement(name = "loan_mock_cut_day")
    private Integer mockCutDay;

    @ConfElement(name = "payment_chinapay_userpay_trans_result_codes")
    private Map<String, String> chinaPayUserPayTransResultCodes;

    @ConfElement(name = "payment_merch_type_info")
    private Map<String, String> merchTypeInfo;

    @ConfElement(name = "payment_chinapay_merchpay_mock")
    private Integer chinapayMerchpayMock;

    @ConfElement(name = "payment_common_bank_deduct_limit")
    private Integer bankDeductLimit;

    @ConfElement(name = "payment_timeount_info")
    private Map<String, Integer> timeoutInfo;

    @ConfElement(name = "payment_test_hengfeng_paydate")
    private String testHengfengPaydate;

    @ConfElement(name = "payment_bank_picture_urls")
    private Map<String, Map<String, Object>> bankPictureUrls;

    @ConfElement(name = "payment_chinapy_merchId_type")
    private Map<String, String> chinapayMerchIdType;

    @ConfElement(name = "payment_validation_msg")
    private Map validationMsg;

    @ConfElement(name = "payment_merchpay_limit")
    private Map merchpayLimit;

    /**
     * 代付规则 by bizCode 限制
     */
    @ConfElement(name = "payment_merchpay_limit_config")
    private List<MerchPayLimitConfig> merchPayLimitConfigList = Lists.newArrayList();

    @ConfElement(name = "payment_limit_alert_emails")
    private List<String> limitAlertEmails;

    @ConfElement(name = "payment_hengfeng_notfound_retry")
    private Integer hfNotfoundRetry;

    @ConfElement(name = "payment_bank_code_config")
    private Map<String, String> bankCodeConfig;

    @ConfElement(name = "payment_user_channel_config")
    private Map<String, String> userChannelConfig;

    @ConfElement(name = "loan_batch_calculate_running_max_minutes")
    private Integer batchCalculateRunningMaxMinutes;

    @ConfElement(name = "creditdata_mock_out_supplier")
    private Integer mockOutSupplier;

    @ConfElement(name = "payment_channel_support_banks")
    private Map<String, List> channelSupportBanks;

    @ConfElement(name = "payment_channel_change_switchs")
    private Map<String, Integer> channelChangeSwitchs;

    @ConfElement(name = "payment_channel_temporary_switch")
    private Integer channelTemporarySwitch;

    @ConfElement(name = "payment_channel_banks_limit")
    private Map<String, Object> channelBanksLimit;


    @ConfElement(name = "payment_baofoopay_userpay_trans_result_codes")
    private Map<String, String> baofoopayUserPayTransResultCodes;

    @ConfElement(name = "payment_bf_pay_count")
    private Integer bfpayCount;

    @ConfElement(name = "payment_temporary_switch")
    private Map<String, Integer> temporarySwitchs;

    @ConfElement(name = "payment_pay_router")
    private Map<String, Object> payRouter;

    @ConfElement(name = "payment_validation_router")
    private Map<String, Object> validationRouter;

    @ConfElement(name = "payment_contract_validation_router")
    private Map<String, Object> contractValidationRouter;

    @ConfElement(name = "payment_change_channel_reason")
    private Map<String, List<String>> changeChannelReason;

    @ConfElement(name = "payment_outerSwitch_fail_reason")
    private Map<String, List<String>> outerSwitchFailReason;

    @ConfElement(name = "payment_chinapy_notfound_retry")
    private Integer chinapyNotfoundRetry;

    @ConfElement(name = "payment_userpay_trans_result_codes")
    private Map<String, String> userPayTransResultCodes;

    @ConfElement(name = "payment_bizCode_support_channels")
    private Map<String, List<String>> bizCodeSupportChannels;

    @ConfElement(name = "payment_validation_mobile_fail_message")
    private Map<String, List<String>> validationMobileFailMessage;

    @ConfElement(name = "payment_nowpay_mock")
    private Integer nowPayMock = 0;

    @ConfElement(name = "payment_app_pay_sync_limit")
    private Integer appPaySyncLimit = 100;

    @ConfElement(name = "payment_app_pay_sync_thread_num")
    private Integer appPaySyncThreadNum = 10;

    @ConfElement(name = "payment_now_pay_timeout")
    private Integer nowPayTimeout = 3600;

    @ConfElement(name = "payment_repay_channel_change_reason")
    private List<String> repayChannelChangeReason;

    @ConfElement(name = "payment_repay_channel_stop_reason")
    private List<String> repayChannelStopReason;

    @ConfElement(name = "payment_change_channel_interval_time")
    private Integer changeChannelIntervalTime;

    @ConfElement(name = "payment_search_log_interval_time")
    private Integer searchLogIntervalTime;

    @ConfElement(name = "payment_wechat_pay_config")
    private Map<String, WeChatConfig> weChatPayConfig;

    @ConfElement(name = "payment_majiabao_wechat_pay_config")
    private Map<String, Map<String, WeChatConfig>> majiabaoWeChatPayConfig;

    /**
     * 请求渠道微信支付使用马甲包配置
     */
    @ConfElement(name = "payment_use_majiabao_wechat_pay_config_channel")
    private List<String> useMaJiaBaoWeChatPayConfigChannel = Lists.newArrayList();

    @ConfElement(name = "payment_wechat_pay_limit_config")
    private WeChatPayLimitConfig weChatPayLimitConfig;

    @Setter
    @ConfElement(name = "payment_wechat_refund_limit_config")
    private WeChatRefundLimitConfig weChatRefundLimitConfig = new WeChatRefundLimitConfig();

    @ConfElement(name = "payment_repay_jd_failed_code")
    private List<String> jdFailedCode;

    @ConfElement(name = "payment_merch_pay_jd_default_trade_subject")
    private String jdMerchPayTradeSubject = "分众小贷放款-还呗";

    @ConfElement(name = "payment_channels_timeOut_time")
    private Map<String, Integer> channelsTimeOutTime;

    @ConfElement(name = "payment_async_userpay_size")
    private Integer asyncUserpaySize = 500;

    @ConfElement(name = "payment_async_userpay_need_change")
    private Integer asyncUserpayNeedChange = 0;

    @ConfElement(name = "payment_yee_pay_count")
    private Integer yeepayCount;

    @ConfElement(name = "payment_clear_asyncRepayLog_day")
    private Integer clearAsyncRepayLogDay;

    @ConfElement(name = "payment_userpay_timeOut_hour")
    private Integer userpayTimeOuthour;

    @ConfElement(name = "payment_userpay_timeOut_hour_v2")
    private Integer userPayTimeOutHourV2;

    @ConfElement(name = "payment_jd_trade_failure_time")
    private Integer jdTradeFailureTime; //单位 分钟

    @ConfElement(name = "payment_jd_trade_notfound_time")
    private Integer jdTradeNotFoundTime; //单位 分钟

    @ConfElement(name = "payment_hf_graceDay")
    private Integer hfGraceDay;    //恒丰宽限期天数

    @ConfElement(name = "payment_wechat_mock_switcher")
    private String wechatMockSwitcher = "false";

    @ConfElement(name = "payment_batch_repay_channels")
    private List<String> batchRepayChannels;

    @ConfElement(name = "wechat_pay_result_mock")
    private Integer wechatPayResultMock = 0;

    @ConfElement(name = "payment_wechat_sync_result_days")
    private Integer wechatSyncResultDays;

    @ConfElement(name = "payment_not_found_time")
    private Integer notFountTime = 10;    //单位：分钟

    @ConfElement(name = "payment_async_repay_thread_size")
    private Integer asyncRepayThreadSize = 100;

    @ConfElement(name = "payment_async_repay_max_size")
    private Integer asyncRepayMaxSize;

    @ConfElement(name = "payment_async_repay_day")
    private Integer asyncRepayDay = 5;

    @ConfElement(name = "payment_card_validation_count")
    private Map<String, Map<String, Object>> cardValidationCount;

    @ConfElement(name = "loan_card_validation_mock_flag")
    private Integer cardValidationMockFlag;

    @ConfElement(name = "payment_channel_biz_config_info")
    private Map<String, Object> channelBizConfigInfo;

    @ConfElement(name = "payment_trans_remove_day")
    private Integer transRemoveDate = 30;

    @ConfElement(name = "payment_validation_remove_day")
    private Integer validationRemoveDate = 30;

    @ConfElement(name = "payment_allinpay_response_status")
    private Map<String, Map<String, PaymentAllinpayTradeStatus>> allinPayResponseStatus;

    @ConfElement(name = "payment_allinpay_query_time_limit")
    private Integer allinPayQueryLimit = 10;

    @ConfElement(name = "payment_lianlianpay_query_time_limit")
    private Integer lianLianPayQueryLimit = 0;

    @ConfElement(name = "payment_allinpay_userpay_count_limit")
    private Integer allinPayUserPayLimit = 2;

    @ConfElement(name = "payment_allinpay_repay_limit")
    private AllinPayRepayLimit allinPayRepayLimit;

    @ConfElement(name = "payment_allin_trade_notfound_time")
    private Integer allinTradeNotFoundTime; //单位 分钟

    @ConfElement(name = "payment_allinpay_userpay_trans_result_codes")
    private Map<String, String> allinpayUserPayTransResultCodes;

    @ConfElement(name = "payment_fuioupay_repay_limit")
    private FuiouRepayLimit fuiouRepayLimit;

    @ConfElement(name = "payment_chinapay_use_ftp")
    private Integer chinapayUseFtp; //

    @ConfElement(name = "payment_wechat_serial_prefix")
    private String weChatSerialPrefix = "S";

    @ConfElement(name = "payment_common_serial_prefix")
    private String commonSerialPrefix;

    @ConfElement(name = "payment_repay_route_switcher")
    private Integer repayRouteSwitcher = 0;

    @ConfElement(name = "payment_support_new_nowpay_os_and_version")
    private Map<String, Integer> supportNewNowpayOSAndVersion;

    @ConfElement(name = "payment_bf_trade_notfound_time")
    private Integer bfTradeNotFoundTime; //单位 分钟

    @ConfElement(name = "payment_lianlianpay_trade_not_found_time")
    private Integer lianLianPayTradeNotFoundTime = 60; //单位 分钟

    @ConfElement(name = "payment_baifubao_channel_config")
    private BaiFuBaoConfigBo baiFuBaoConfigBo = new BaiFuBaoConfigBo();

    @ConfElement(name = "payment_flag_channels_config")
    private Map<String, String> flagChannelMap;

    @ConfElement(name = "payment_baofoo_pay_check_contract_no_switch")
    private Integer baofooPayCheckContractNoSwitch;

    @ConfElement(name = "payment_allin_pay_check_contract_no_switch")
    private Integer allinPayCheckContractNoSwitch;

    /**
     * 此时间间隔内
     * 验卡四要素（三要素）相同且成功的，直接返回成功
     * 单位 小时
     */
    @ConfElement(name = "card_validation_success_interval_in_hours")
    private Integer cardValidationSuccessIntervalInHours = null;

    @ConfElement(name = "payment_bf_contract_valid_card_code_mock")
    private Integer bfContractValidCardCodeMock;

    @ConfElement(name = "payment_wechat_api_test_merchids")
    private Map<String, String> wechatApiTestMerchIds;

    @ConfElement(name = "payment_wechat_main_app_use_biz_codes")
    private List<String> weChatMainAppUseBizCodes;

    @ConfElement(name = "payment_data_transfer_segment_size")
    private Integer dataTransferSegmentSize = 100;

    @ConfElement(name = "payment_merch_ids_config")
    private Map<String, String> merchIdMemo;

    @ConfElement(name = "payment_uid_biz_code_rule_config")
    private Map<String, List<String>> uidBizCodeRules;

    @ConfElement(name = "payment_allin_contract_error_codes")
    private List<String> allinContractErrorCodes;

    @ConfElement(name = "payment_allin_contract_vcode_error_codes")
    private List<String> allinContractVcodeErrorCodes;

    @ConfElement(name = "payment_fuiou_protocol_pay_configs")
    private Map<String, String> fuiouProtocolPayConfigs;

    @ConfElement(name = "payment_fuiou_pay_user_ip")
    private String paymentFuiouPayUserIp;

    @ConfElement(name = "payment_cmbc_pay_info")
    private Map<String, PaymentCMBCPayInfoVo> paymentCMBCPayInfo;

    @ConfElement(name = "payment_merchPay_bizCode_product")
    private Map<String, String> paymentMerchPayBizCodeProduct;

    @ConfElement(name = "payment_merch_trans_serial_map")
    private MerchTransSerialMapBo merchTransSerialMapBo;

    @ConfElement(name = "payment_merch_trans_serial_map_v2")
    private MerchTransSerialMapBo merchTransSerialMapBoV2;

    @ConfElement(name = "payment_credit_card_repay_channel_config")
    private CreditCardRepayChannelConfig creditCardRepayChannelConfig;

    /**
     * 信用卡还款营销池余额预警
     */
    @ConfElement(name = "payment_credit_card_repay_marketing_balance_alert")
    private CreditCardRepayMarketingBalanceAlertConfig creditCardRepayMarketingBalanceAlertConfig;

    /**
     * 「应用基础配置」公对公打款基础配置
     */
    @ConfElement(name = "payment_corporate_merch_pay_config")
    private InnerCorporateMerchPayConfig innerCorporateMerchPayConfig;

    /**
     * 「mgr」公对公打款配置
     */
    @ConfElement(name = "payment_pay_mgr_corporate_merch_pay")
    private PayMgrCorporateMerchPayConfig payMgrCorporateMerchPayConfig;

    /**
     * 扣款银行卡开卡行基础配置
     */
    @ConfElement(name = "payment_bank_for_deduct_base_config")
    private BankForDeductBaseConfig bankForDeductBaseConfig;

    /**
     * 统一灰度开关
     */
    @ConfElement(name = "payment_fun_gray_switch")
    private FunSwitchWithUidGrayConfig funGraySwitch;

    /**
     * 统一灰度开关-升级版，可以基于任何字符串灰度
     */
    @ConfElement(name = "payment_fun_smart_gray_switch")
    private FunSwitchSmartGrayConfig funSmartGraySwitch = new FunSwitchSmartGrayConfig();

    @ConfElement(name = "payment_jxd_merch_id")
    private List<String> jxdMerchIdList = Lists.newArrayList();

    /**
     * 渠道配置优化统一开关
     */
    @ConfElement(name = "payment_channel_config_optimize_switch")
    private ChannelConfigOptimize channelConfigOptimizeSwitch;

    /**
     * 「mgr」非足额代扣配置
     */
    @ConfElement(name = "payment_pay_mgr_not_full_pay_withhold")
    private NotFullWithholdConfig notFullWithholdConfig;

    /**
     * searchLog接口返回失败原因关键词
     */
    @ConfElement(name = "payment_search_log_return_message_keyword")
    private SearchLogReturnMsgKeyword searchLogReturnMsgKeyword;

    /**
     * 分渠道基础配置
     */
    @ConfElement(name = "payment_pay_channel_base_config")
    private PayChannelBaseConfig payChannelBaseConfig;

    /**
     * 支付监控消息相关配置
     */
    @ConfElement(name = "payment_pay_monitor_msg")
    private PayMonitorInfoConfig payMonitorInfoConfig;

    /**
     * 报文网关基础配置
     */
    @ConfElement(name = "payment_pay_gw_base_config")
    private PayGwBaseConfig payGwBaseConfig;

    /**
     * 支付渠道基础URL相关配置「仅开发使用」
     */
    @ConfElement(name = "payment_pay_channel_base_url")
    private PayChannelBaseUrlConfig payChannelBaseUrlConfig;

    /**
     * 限流服务
     */
    @ConfElement(name = "payment_rate_limit")
    private RateLimitConfig rateLimitConfig;

    /**
     * 取数模版
     */
    @ConfElement(name = "payment_obtain_data_by_self_config")
    private Map<String, List<ObtainDateExpressionBo>> obtainDataBySelfConfig = new HashMap<>();

    /**
     * 网关配置映射，Key=payChannel +"_" + businessType , value = {"interfaceId":"xx","appId":"xx"}
     */
    @ConfElement(name = "payment_mapping_paygw_config")
    private Map<String, String> payGwMapping = Maps.newHashMap();

    /**
     * 连连支持的分账商户数
     */
    @ConfElement(name = "payment_lianlianpay_support_share_merchant_num")
    private Integer lianLianPaySupportShareMerchantNum = 3;

    /**
     * 批量代付配置
     */
    @ConfElement(name = "payment_batch_merch_pay_config")
    private BatchMerchPayConfig batchMerchPayConfig = new BatchMerchPayConfig();

    /**
     * event job执行等待时间
     */
    @ConfElement(name = "payment_sharding_event_timeout")
    private Integer shardingEventTimeout = 50;

    /**
     * 交易查询日期跨度
     */
    @ConfElement(name = "payment_search_trans_log_interval_day")
    private Integer searchTransLogIntervalDay = 3;

    /**
     * 交易类型转换code 中文转换
     */
    @ConfElement(name = "payment_trans_type_en_zh_mapping")
    private Map<String, String> transTypeEnZhMapping = Maps.newHashMap();

    /**
     * 交易结果code 中文转换
     */
    @ConfElement(name = "payment_trans_result_en_zh_mapping")
    private Map<String, String> transResultEnZhMapping = Maps.newHashMap();

    /**
     * 异步还款job执行参数
     */
    @ConfElement(name = "payment_async_handle_executor_param_config")
    private AsyncHandleExecutorParamConfig asyncHandleExecutorParamConfig = new AsyncHandleExecutorParamConfig();

    /**
     * 异步转同步开关
     */
    @ConfElement(name = "payment_async_repay_immediate_switch")
    private Integer asyncRepayImmediateSwitch = 0;

    /**
     * 需要返回加密的商户信息的系统，配置值为 r_e
     */
    @ConfElement(name = "payment_merch_id_config_info_encrypt_re")
    private List<String> merchIdConfigInfoEncrypt = Lists.newArrayList();

    /**
     * 敏感字段枚举
     */
    @ConfElement(name = "payment_merch_id_config_info_encrypt_key")
    private List<String> merchIdConfigInfoEncryptKey = Lists.newArrayList();

    /**
     * 共享协议号失效的资方code
     */
    @ConfElement(name = "payment_invalid_share_contract_no_fund_code")
    private List<String> invalidShareContractNoFundCode = Lists.newArrayList();

    /**
     * 不支持协议号共享的渠道
     */
    @ConfElement(name = "payment_not_support_contract_no_channel")
    private List<String> notSupportContractNoChannel = Lists.newArrayList();

    /**
     * 接口支持查询的交交易类型
     */
    @ConfElement(name = "payment_api_support_search_trans_type")
    private Map<String, List<String>> apiSupportSearchTransType = Maps.newHashMap();

    /**
     * 同步指定交易类型下指定渠道的交易状态
     */
    @ConfElement(name = "payment_sync_transtype_mapping_paychannel_trans")
    private Map<String, List<String>> syncTransTypeMappingPayChannelTrans = Maps.newHashMap();

    /**
     * cmbc限流时休眠时间：单位毫秒
     */
    @ConfElement(name = "payment_cmbc_rate_limit_sleep_time")
    private Integer cmbcRateLimitSleepTime = 0;

    /**
     * 渠道路由默认配置
     */
    @ConfElement(name = "payment_channel_router_config")
    private ChannelRouterConfig channelRouterConfig = new ChannelRouterConfig();

    /**
     * 渠道轮询配置
     */
    @ConfElement(name = "payment_channel_polling_config")
    private ChannelPollingConfig channelPollingConfig = new ChannelPollingConfig();

    /**
     * cmbc支付限制配置
     */
    @Setter
    @ConfElement(name = "payment_cmbc_merch_pay_limit_config")
    private CmbcMerchPayLimitConfig cmbcMerchPayLimitConfig = new CmbcMerchPayLimitConfig();

    /**
     * 渠道方返回 NOT_FOUND hold的时间，value单位：分
     */
    @ConfElement(name = "payment_channel_trade_not_found_time")
    private Map<String, Integer> channelTradeNotFoundTime = Maps.newHashMap();

    /**
     * 银企直连打款使用外部账户（收付款账户）的bizCode
     */
    @ConfElement(name = "payment_cmbc_pay_use_out_account")
    private List<String> cmbcPayUseOutAccount = Lists.newArrayList();

    /**
     * 银企直连打款 3.1.支付 特殊参数校验
     */
    @ConfElement(name = "payment_cmbc_payment_param_check")
    private List<String> cmbcPaymentParamCheck = Lists.newArrayList();

    /**
     * 渠道方返回 UNKNOWN hold的时间，value单位：小时
     */
    @ConfElement(name = "payment_channel_trade_unknown_hold_time")
    private Map<String, Integer> channelTradeUnknownHoldTime = Maps.newHashMap();

    /**
     * 渠道方响应 message 和 hb code 映射配置
     */
    @ConfElement(name = "payment_resp_message_mapping_hb_code")
    private RespMessageMappingHBCodeConfig respMessageMappingHBCodeConfig = new RespMessageMappingHBCodeConfig();

    /**
     * 渠道方响应 message 和 hb code 映射配置
     */
    @ConfElement(name = "payment_resp_message_mapping_hb_code1")
    private RespMessageMappingHBCodeConfig respMessageMappingHBCodeConfig1 = new RespMessageMappingHBCodeConfig();

    /**
     * 渠道方响应 message 和 hb code 映射配置
     */
    @ConfElement(name = "payment_resp_message_mapping_hb_code2")
    private RespMessageMappingHBCodeConfig respMessageMappingHBCodeConfig2 = new RespMessageMappingHBCodeConfig();

    /**
     * 渠道方响应 message 和 hb code 映射配置
     */
    @ConfElement(name = "payment_resp_message_mapping_hb_code3")
    private RespMessageMappingHBCodeConfig respMessageMappingHBCodeConfig3 = new RespMessageMappingHBCodeConfig();

    /**
     * 外部渠道回调信息配置
     */
    @ConfElement(name = "payment_channel_call_back_info_config")
    private List<ChannelCallBackInfoConfig> channelCallBackInfoConfigs = Lists.newArrayList();

    /**
     * 还款message-hbcode映射配置目录
     */
    @ConfElement(name = "payment_repay_msg_hbcode_config_list")
    private List<String> repayMsgHbCodeMappingConfigList = Lists.newArrayList();

    /**
     * 协议号需要hb生成的渠道
     */
    @ConfElement(name = "payment_contract_no_self_create_channels")
    private List<String> contractNoSelfCreateChannels = Lists.newArrayList();

    /**
     * 异步查询返现交易结果的的时间，value单位：分
     */
    @ConfElement(name = "payment_merch_pay_query_result_time")
    private Map<String, Integer> merchPayQueryResultTime = Maps.newHashMap();

    /**
     * 撞库数据集属性映射
     */
    @ConfElement(name = "payment_silent_sign_property_map")
    private Map<String,String> silentSignPropertyMap = Maps.newHashMap();

    /**
     * 不同业务流对应的线程池配置
     */
    @ConfElement(name = "payment_thread_pool_param_config")
    private Map<String, ThreadPoolParamConfig> threadPoolParamConfigMap = Maps.newHashMap();
}
