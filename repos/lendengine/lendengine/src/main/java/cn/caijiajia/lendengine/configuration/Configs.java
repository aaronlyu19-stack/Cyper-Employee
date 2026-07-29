/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted input any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.lendengine.bo.*;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.config.*;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.common.preloan.PreLendExpireConfigBo;
import cn.caijiajia.lendengine.common.preloan.PreLendStatusCheckBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.paymentengine.common.configuration.DepositAccountInfoConfig;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchWithUidGrayConfig;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.*;


@AppConf
@Setter
@Getter
public class Configs {

    /**
     * 营销优惠券等待试算折扣时长（毫秒）
     */
    @ConfElement(name = "lendengine_market_coupon_loantrial_waiting_config")
    Integer marketCouponLoanTrialWaiting = 1000;
    /**
     * 优惠券与资方解耦券列表
     */
    @ConfElement(name = "lendengine_decoupling_bank_coupon_list_config")
    List<String> decouplingBankCouponList;
    /**
     * 通用业务决策
     */
    @ConfElement(name = "lendengine_general_strategy")
    private GeneralStrategyConfig generalStrategyConfig;
    /**
     * 借款路由 4.0
     */
    @ConfElement(name = "lendengine_lend_route_v4")
    private LendRouteV4Config lendRouteV4Config;
    /**
     * 网络代理
     */
    @ConfElement(name = "lendengine_network_proxy")
    private NetworkProxyConfig networkProxyConfig;
    /**
     * 信贷协议相关配置
     */
    @ConfElement(name = "lendengine_credit_agreement")
    private CreditAgreementConfig creditAgreementConfig = new CreditAgreementConfig();
    @ConfElement(name = "loanproduct_seamless_bank")
    private List<String> seamlessBanks;
    /**
     * 需强制走轻资产试算渠道的资方
     */
    @ConfElement(name = "lendengine_special_light_asset")
    private List<String> specialLightAsset;
    @ConfElement(name = "lendengine_max_lend_amount_config")
    private MaxLendAmountConfig maxLendAmountConfig;
    @ConfElement(name = "lendengine_stage_config")
    private StageConfig stageConfig;
    @ConfElement(name = "loan_bank_asset_conf")
    private JSONObject bankAssetConf;
    @ConfElement(name = "loanproduct_boc_configs")
    private BocConfigs bocConfigs;
    @ConfElement(name = "loanproduct_cash_show_contract_config")
    private Map<String, CashShowContractConfig> cashShowContractConfigMap;
    @ConfElement(name = "loanproduct_lend_assetId_config")
    private LendAssetIdConfigBo lendAssetIdConfig;
    @ConfElement(name = "bank_credit_limit")
    private JSONObject bankCreditLimit;
    @ConfElement(name = "loan_weixin_no")
    private String weixinNo = "huanbei_loan";
    @ConfElement(name = "loanproduct_check_identificaiton_valid_switcher")
    private String idValidSwitcher;
    @ConfElement(name = "loanproduct_product_id_config")
    private Map<String, String> productIdConfig;
    @ConfElement(name = "loanproduct_stage_list_use_route")
    private Integer stageListUseRoute;
    @ConfElement(name = "loanproduct_assertId_mapping_bank")
    private Map<String, String> mappingBank;
    @ConfElement(name = "loan_mock_cut_day")
    private Integer mockCutDay;
    @ConfElement(name = "loan_cut_day_start_hour")
    private Integer cutDayStartHour;
    @ConfElement(name = "loanproduct_lend_cancel_days")
    private Integer lendCancelDays = 4;
    /*********************以下为新增的************************/

    @ConfElement(name = "loanproduct_loanPurpose_bank_list")
    private List<String> loanPurposeBanks;      //需要去bankgateway查询借款用途的银行渠道列表
    @ConfElement(name = "loanproduct_loanQuestions_bank_list")
    private List<String> loanQuestionsBanks;      //需要去bankgateway查询借款调查问卷的银行渠道列表
    @ConfElement(name = "loanproduct_question_page_announcement")
    private Map<String, String> questionPageAnnouncement;
    @ConfElement(name = "loanproduct_card_call_bankgateway_bank_list")
    private List<String> cardCallBankgatewaybanks;      //需要去bankgateway查询卡的银行渠道列表
    @ConfElement(name = "loanproduct_credit_channel_fee_rate")
    private Map<String, Double> creditChannelFeeRate;
    @ConfElement(name = "loanproduct_lend_amount_config")
    private LendAmountConfig lendAmountConfig;
    @ConfElement(name = "loanproduct_loan_config")
    private LoanConfigBo loanConfigBo;
    /**
     * 异常订单相关配置
     */
    @ConfElement(name = "lendengine_block_lend")
    private BlockLendConfig blockLendConfig;
    @ConfElement(name = "loanproduct_channel_largeloan")
    private LargeLoanConfig largeLoanConfig;
    @ConfElement(name = "loanproduct_seamless_coupon_config")
    private Map<String, Boolean> seamlessCouponConfig;
    @ConfElement(name = "lendengine_calc_reward_config")
    private CalcLendCashConfig calcRewardAmountConfig;
    @ConfElement(name = "loanproduct_cash_proposes")
    private List<LendPurpose> cashLoanProposes;
    @ConfElement(name = "loanproduct_prompt_lend")
    private String promptMsg;
    @ConfElement(name = "loanproduct_firstLend_Optimize")
    private Integer firstLendOptimize = 1;
    @ConfElement(name = "lendengine_coupon_unsupport_config")
    private CouponUnSupportConf couponUnSupportConfig;
    //轮询允许期限 单位:小时
    @ConfElement(name = "lendengine_poll_interval")
    private Integer lendPollInterval;
    @ConfElement(name = "loanproduct_assetId_mapping_lend_debit_card_config")
    private MappingLendDebitCardConfig mappingLendDebitCardConfig;
    /**
     * 资方借款最低金额
     */
    @ConfElement(name = "lendengine_min_lend_amount_config")
    private MinLendAmountConfig minLendAmountConfig;
    @ConfElement(name = "lendengine_product_support_bank_config")
    private Map<String, List<String>> productSupportBank;
    @ConfElement(name = "lendengine_max_event_handle_times_on_failed")
    private Integer maxEventHandleTimesOnFailed = 10;
    @ConfElement(name = "lendengine_gray_level_switch")
    private GrayLevelSwitchConfig grayLevelSwitchConfig;
    @ConfElement(name = "lendengine_split_params")
    private SplitParamsConfig splitParamsConfig;
    @ConfElement(name = "lendengine_need_open_account_banks_config")
    private List<String> needOpenAccountBanks;
    @ConfElement(name = "lendengine_query_account_biz_type_config")
    private List<String> queryAccountBizType;       //直接查账户获取额度的业务类型
    /**
     * {
     * "maxHoldDays": 3,
     * "intervalDays": 1,
     * "dayOfHours": 16,
     * "hourOfMinutes": 0,
     * "minuteOfSecond": 0
     * }
     */
    @ConfElement(name = "lendengine_polling_hold_config")
    private PollingHoldConfig pollingHoldConfig;  // hold帐配置
    @ConfElement(name = "lendengine_bank_mapping_config")
    private List<BankMappingConfig> bankMappingConfigs;
    @ConfElement(name = "lendengine_fixed_rate_max")
    private Double fixedRatMax = 24.0;
    @ConfElement(name = "lendengine_message_exchange_rate_limiter_config")
    private Map<String, Integer> messageExchangeRateLimiterConfig;
    /**
     * 是否统计借款全流程时间节点开关
     */
    @ConfElement(name = "lendengine_lend_flow_log_switch")
    private Integer flowLogSwitch = 1;
    @ConfElement(name = "lendengine_sync_asset_limit_switch")
    private Integer syncLightAssetLimit = 0;
    @ConfElement(name = "lendengine_get_config_keys_switch")
    private Integer getConfigKeysValueSwitch = 0;
    /**
     * 借款输入项开关
     */
    @ConfElement(name = "lendengine_input_key_switch")
    private Map<String, Integer> inputKeySwitchConfig;
    @ConfElement(name = "lendengine_new_account_balance_switch")
    private Integer newAccountBalanceSwitch = 0;
    /**
     * input输入项一次从loan取值，如果loan没返回值，则取配置默认值
     */
    @ConfElement(name = "lendengine_input_keys_config")
    private Map<String, Object> inputKeysConfig;
    @ConfElement(name = "lendengine_confplus_bankgateway_switch")
    private Integer confSwitch = 1;
    @ConfElement(name = "lendengine_stage_config_new")
    private StageConfig stageConfigNew;
    @ConfElement(name = "lendengine_fun_gray_switch")
    private FunSwitchWithUidGrayConfig funGraySwitch;
    @ConfElement(name = "lendengine_union_loan_assetId_config")
    private Map<String, List<String>> unionLoanAssetIds;
    /**
     * REQ-34839 暂无头寸资金列表（列表2）数据源：月度排期资金包配置（由 fundconfig 在运营维护正式排期时按月推送）。
     * 结构 Map&lt;月份(yyyy-MM), List&lt;assetId&gt;&gt;，用于路由链路计算暂无头寸资金列表
     * （暂无头寸资金列表 = 月度排期资金包 − 头寸通过资金包）。
     */
    @ConfElement(name = "fundconfig_monthly_schedule_assets")
    private Map<String, List<String>> monthlyScheduleAssets;
    /**
     * LE配置
     */
    @ConfElement(name = "lendengine_loan_audit_time_config")
    private LoanAuditSyncCallTimeConfig loanAuditSyncCallTimeConfig;
    /**
     * LE配置
     */
    @ConfElement(name = "lendengine_time_config")
    private LETimeConfig leTimeConfig;
    @ConfElement(name = "loan_api_bt")
    private List<String> apiBtList = Lists.newArrayList(
            BusinessTypeEnum.RONG360_BT.toString(),
            BusinessTypeEnum.FANLI_BT.toString(),
            BusinessTypeEnum.WACAI_BT.toString(),
            BusinessTypeEnum.U51_BT.toString(),
            BusinessTypeEnum.ZHAOLIAN_BT.toString());
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerMap;
    /**
     * 统一灰度开关
     */
    @ConfElement(name = "lendengine_fun_gray_switch_new")
    private FunSwitchSmartGrayConfig funGraySwitchNew;
    /**
     * 定制输入项
     */
    @ConfElement(name = LEConstants.CONFIG_SEAMLESS_INPUT_CONF_KEY)
    private Map<String, SeamlessInputConfig> seamlessInputConfig;
    /**
     * 风控过审拒绝订单，需要引导用户重新借款的code
     */
    @ConfElement(name = "lendengine_reak_risk_te_flag_code_list")
    private List<String> realRiskTECodeList;
    /**
     * 直销客户默认分期配置
     */
    @ConfElement(name = "lendengine_direct_sale_default_stage_config")
    private DirectSaleUserDefaultStageBo directSaleDefaultStage;
    /**
     * 资金方信息
     */
    @ConfElement(name = ConfigContextConts.FUNDS_PARTNER_CONFIG)
    private Map<String, FundsPartner> fundsPartnerConfig;
    @ConfElement(name = "ScheduleFundsLimit")
    @Deprecated
    private Map<String, String> tcWeNaAssetMap;
    @ConfElement(name = BizFlowConstants.LE2_ADMISSION_LEND_AMOUNT_UNIT_LIMIT)
    private Map<String, Integer> lendAmountUnitMap;
    @ConfElement(name = BizFlowConstants.BANK_FIXED_EXCLUDED_MAP)
    private Map<String, List<String>> specialExclude;
    @ConfElement(name = "lendengine_all_config_in")
    private LendEngineConfig lendEngineConfig;
    //可用优惠券最小数
    @ConfElement(name = "valid_coupon_number_min")
    private Integer validCouponNumberMin = 0;
    @ConfElement(name = "campaign_loan_strategy")
    private Map<String, String> campaignLoanStrategy;
    // 借款第四步抛出异常的code码
    @ConfElement(name = "lend_confirm_throw_error_code")
    private List<Integer> lendConfirmThrowErrorCode = Lists.newArrayList();
    @ConfElement(name = "focus_loan_zhx_asset_id_list")
    private List<String> focusLoanZhxAssetIdList = Lists.newArrayList("FOCUS_LOAN_ZHX", "FOCUS_LOAN_ZHX_FDB", "FOCUS_LOAN_JDJQ_ZHX_FDB");
    @ConfElement(name = "lendengine_metricQuery_listSize")
    private Integer metricQuerySize = 20;
    /**
     * 产品方案升级空跑灰度开关
     */
    @ConfElement(name = "lendengine_run_in_vain_heavy_lend_plan_gray")
    private Integer runInVainHeavyLendPlanGray = 0;
    /**
     * 产品方案超时时间（以毫秒为单位）
     */
    @ConfElement(name = "lendengine_heavy_lend_plan_timeout_config")
    private Integer heavyLendPlanTimeOutConfig = 2000;
    /**
     * 产品方案相关配置
     */
    @ConfElement(name = "lendengine_heavy_lend_plan_config")
    private Map<String, Object> heavyLendPlanConfig;
    /**
     * 产品方案升级空跑灰度开关
     */
    @ConfElement(name = "lendengine_heavy_lend_plan_gray")
    private Map<String, Integer> heavyLendPlanGray;
    @ConfElement(name = "lendengine_credit_sparkling_config")
    private CreditSparklingConfig creditSparklingConfig = new CreditSparklingConfig();
    /**
     * 对客额度支持的业务类型
     */
    @ConfElement(name = "lendengine_support_customer_limit_bizType_list")
    private List<String> supportCustomerLimitBizTypeList;
    /**
     * 根据该配置获取放款调用路径
     */
    @ConfElement(name = "bank_proxy_conf")
    private JSONObject bankProxyConf;
    /**
     * 产品补件项配置
     */
    @ConfElement(name = "lendengine_product_supplement_config_lend_submit")
    private List<ProductSupplementConfig> productSupplementConfigListSubmit = new ArrayList<>(0);
    /**
     * 产品补件项配置
     */
    @ConfElement(name = "lendengine_product_supplement_config_lend_match")
    private List<ProductSupplementConfig> productSupplementConfigListLendMatch = new ArrayList<>(0);
    @ConfElement(name = "lendengine_asset_default_tags")
    private Map<String, String> assetDefaultTags = new HashMap<>(0);
    @ConfElement(name = "lendengine_lend_hold_auto_release")
    private Map<String, LendHoldAutoReleaseConfig> lendHoldAutoRelease;
    @ConfElement(name = "paymentcore_deposit_accountinfo")
    private DepositAccountInfoConfig depositAccountInfos;
    @ConfElement(name = "lendengine_lend_limit_token_retry_times")
    private int lendLimitTokenRetryTimes = 5;
    /**
     * 借款流程bizFlow 1.5相关
     */
    @ConfElement(name = "lendengine_process_bizFlow")
    private Map<String, String> lendProcessBizFlow;
    /**
     * 身份证信息校验配置
     */
    @ConfElement(name = "lendengine_identification_info_check_config")
    private List<IdentificationInfoCheckConfig> identificationInfoCheckConfigs = new ArrayList<>();
    /**
     * 断直连风控审核配置
     */
    @ConfElement(name = "lendengine_cutline_lend_audit_config")
    private Map<String, CutlineLendAuditConfig> cutlineLendAuditConfigs = new HashMap<>(0);
    /**
     * 交易白名单调用魔方超时时间（以毫秒为单位）
     */
    @ConfElement(name = "lendengine_white_list_magic_timeout_config")
    private Integer whiteListMagicTimeoutConfig = 200;
    /**
     * 业务流程key配置
     */
    @ConfElement(name = "lendengine_biz_flow_key_config")
    private BizFlowKeyConfig bizFlowKeyConfig;
    /**
     * 额度重审判断开关
     */
    @ConfElement(name = "lendengine_limit_review_gray_config")
    private Integer limitReviewSwitchConfig = 0;
    /**
     * 借款第一步额度重审超时配置
     */
    @ConfElement(name = "lendengine_limit_review_magic_config")
    private Map<String, String> limitReviewMagicConfig = new HashMap<>() {
        {
            put("timeout", "200");
            put("keyA", "r_advertiseview_r_listhub_lbsmh_list");
            put("keyB", "r_advertiseview_r_csl_ist_G202207011v1");
        }
    };
    /**
     * 网络加速代理本地随机-资方列表-最终版本
     */
    @ConfElement(name = "hbloandeal_proxy_random_bank_end_list")
    private List<IpAssetBo> proxyRandomBankEndList;
    /**
     * 网络加速代理本地随机-域名配置（支持IPV4/IPV6）
     */
    @ConfElement(name = "hbloandeal_proxy_ip_config")
    private Map<String, Map<String, IpConfigBo>> proxyIpConfig;

    /**
     * 借款需传多id的资方列表，如果只需要飘一个id不需要配置在此
     * key:当前借款的资方code
     * value:hbloandeal_proxy_random_bank_end_list配置中的 assetBank
     */
    @ConfElement(name = "lendengine_many_proxy_ip_asset_config")
    private Map<String,List<String>> manyIpAssetList;
    /**
     * 需要保存的协议参数字段列表
     */
    @ConfElement(name = "lendengine_contract_trans_param_fields")
    private List<String> contractTransParamField = Arrays.asList("signDate", "totalWarrantyFee", "annualFeeRate", "channel", "businessType",
            "productCd", "loanStartDate", "loanEndDate", "repayDay", "iv", "operationSystem", "appMarket");
    /**
     * 预借款状态校验配置
     */
    @ConfElement(name = "lendengine_pre_lend_status_check_config")
    private PreLendStatusCheckBo preLendStatusCheckConfig;
    /**
     * 预借款审核过期配置
     */
    @ConfElement(name = "lendengine_pre_lend_audit_expire_config")
    private PreLendExpireConfigBo preLendExpireConfig;
    // 轻资产轮询允许期限 单位:小时
    @ConfElement(name = "lendengine_light_poll_interval")
    private Integer lendLightPollInterval = 168;
    // 轻资产轮询上限次数
    @ConfElement(name = "lendengine_light_poll_count")
    private Integer lendLightPollCount = 10;
    /**
     * 优惠券接口响应耗时阈值
     */
    @ConfElement(name = "lendengine_api_cost_config")
    private Map<String, String> couponFrontApiCostConfig;
    /**
     * 首借标签配置
     */
    @ConfElement(name = "lendengine_first_loan_tag")
    private String firstLoanTag = "clc_usr_if_lnd_hvy";

    /**
     * 业务类型最高借款
     */
    @ConfElement(name = "lendengine_bisiness_type_max_trade_limit")
    private Map<String, Integer> businessTypeMaxTradeLimit = ImmutableMap.of("CASH", 20000000, "BUSINESS_LOAN", 30000000);

    /**
     * 还享花路由配置
     */
    @ConfElement(name = "lendengine_flash_route_config")
    private FlashRouteConfig flashRouteConfig = new FlashRouteConfig();

    /**
     * 借款耗时埋点kafka发送灰度
     */
    @ConfElement(name = "hbloandeal_lend_cost_kafka_gray_config")
    private Integer lendCostKafkaGrayConfig = 0;

    /**
     * 借款耗时埋点kafka相关配置
     */
    @ConfElement(name = "hbloandeal_lend_cost_kafka_info_config")
    private KafkaConfigBo lendCostKafkaInfoConfig;

    /**
     * 重转轻灰度 - by 实验灰度
     */
    @ConfElement(name = "hbloandeal_heavy_to_light_test_gray_config")
    private Integer heavyToLightTestGrayConfig = 0;

    /**
     * 轻资产非预借款走还呗试算资方列表
     */
    @ConfElement(name = "lendengine_lightHb_scheme_assetId_config")
    private List<String> lightHbSchemeAssetIdConfig;

    /**
     * 预借款调额调价异步开关
     */
    @ConfElement(name = "lendengine_preloan_adjust_async_open")
    private Integer adjustAsyncOpen = 0;

    /**
     * 预借款调用风险调额调价超时时间（单位：毫秒）
     */
    @ConfElement(name = "lendengine_pre_lend_adjust_time_out")
    private Integer preLendAdjustTimeOut = 2000;

    /**
     * 小贷流程发送审核消息开关 1位开默认，0 为关
     */
    @ConfElement(name = "lendengine_audit_msg_send_swith")
    private Integer sendAuditMsgForCqxd = 1;


    /**
     * 额度重审后预借款灰度开关,0关闭,1打开
     */
    @ConfElement(name = "hbloandeal_limit_review_preloan_gray_config")
    private Integer limitReviewPreloanGrayConfig = 0;


    /**
     * 借款路由通过率模型版本（采用实验组分流）
     */
    @ConfElement(name = "lendengine_lend_route_pass_model_version")
    private String lendRoutePassModelVersion = "v2";

    /**
     * 24权益hold单配置
     */
    @ConfElement(name = "lendengine_24_equity_conf")
    private EquityConf equityHoldConf = new EquityConf();

    /**
     * 准入排序策略输出为空时的兜底资方
     */
    @ConfElement(name = "lendengine_route_default_asset_id")
    private String routeDefaultAssetId = "ZYB-ZYB";

    /**
     * 24权益hold单配置
     */
    @ConfElement(name = "lendengine_24_equity_conf_light")
    private Map<String, EquityConf> lightEquityHoldConfMap = new HashMap<>();

    /**
     * 数据清洗配置
     * key = 类型 value = 配置
     */
    @ConfElement(name = "lendengine_clean_config_map")
    private Map<String,DataCleanConfig> cleanConfigMap= new HashMap<>();

    /**
     * push hod策略配置
     */
    @ConfElement(name = "lendengine_push_hold_decision_conf")
    private PushHoldDecisionConf pushHoldDecisionConf = new PushHoldDecisionConf();

    /**
     * 24试算灰度配置
     */
    @ConfElement(name = "lendengine_24_trial_gray_conf")
    private Map<String, Boolean> trialAssetConfig = new HashMap<>();


    /**
     * 首次试算是否勾选权益
     */
    @ConfElement(name = "hbloandeal_first_trialscheme_selected_equity")
    private Integer firstTrialSchemeSelectedEquity = 0;

    /**
     * 24试算资金方对应利率配置
     */
    @ConfElement(name = "lendengine_24_fee_rate_conf")
    private Map<String, String> twentyFourFeeRateConf = new HashMap<>();

    /**
     * 新户过滤配置
     */
    @ConfElement(name = "lendengine_new_apply_user_filter_config")
    private NewApplyUserFilterConfig newApplyUserFilterConfig = new NewApplyUserFilterConfig();

    /**
     *  渠道利率映射
     */
    @ConfElement(name = "lendengine_channel_pricing_mapping")
    private Map<String, String> channelPricingMapping = new HashMap<>();

}



