package cn.caijiajia.accountingoperation.configuration;


import cn.caijiajia.accountingoperation.bo.*;
import cn.caijiajia.accountingoperation.bo.abs.ABSConfigBo;
import cn.caijiajia.accountingoperation.bo.chargeup.ChargeUpConfigBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductConfigBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductSubmitV2Config;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayConfig;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateConfigBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.RepayReserveConfigBo;
import cn.caijiajia.accountingoperation.bo.reserverepay.ReserveFlowMigrateConfigBo;
import cn.caijiajia.accountingoperation.bo.tag.TagSubmitResultConfig;
import cn.caijiajia.accountingoperation.common.bo.*;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.constant.BizFlowConfig;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.accountregulation.AccountRegulation;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Data
public class Configs {
    public static final Integer MOCK_FLAG_ON = 1;

    @ConfElement(name = "accountingoperation_s3_template_config")
    private List<TemplateFileBo> templateFileBos;

    @ConfElement(name = "accountingoperation_excel_max_size_config")
    private Integer excelMaxSize = 1000;

    @ConfElement(name = "accountingoperation_charge_up_config")
    private Object chargeConfigs = new Object();

    @ConfElement(name = "accountingoperation_charge_up_config_v2")
    private Object chargeConfigsV2 = new Object();

    @ConfElement(name = "accountingoperation_collection_account_map")
    private Map<String, Object> accountingoperationCollectionAccountMap;

    @ConfElement(name = "accountingoperation_fail_order_config")
    private FailOrderConfig failOrderConfig = new FailOrderConfig();

    /**
     * 还款冲销配置
     */
    @ConfElement(name = "accountingoperation_repay_reverse_config")
    private RepayReverseConfig repayReverseConfig = new RepayReverseConfig();

    @ConfElement(name = "accountingoperation_repay_all_banks")
    private List<String> accountingoperationNeedRepayAllBanks;

    @ConfElement(name = "loan_bank_configs")
    private BankConfigBo bankConfig;

    @ConfElement(name = "accountingoperation_offline_repay_config")
    private OfflineRepayConfig offlineRepayConfig = new OfflineRepayConfig();

    @ConfElement(name = "accountingoperation_offline_repay_order_configs")
    private OfflineRepayOrderConfigBo offlineRepayOrderConfigBo = new OfflineRepayOrderConfigBo();

    @ConfElement(name = "accountingoperation_new_hf_stage_order_time_limit")
    private String newHfStageOrderTimeLimit;

    @ConfElement(name = "accountingoperation_refund_trial_limit")
    private RefundTrialConfigBo refundTrialConfigBo;

    @ConfElement(name = "accountingoperation_cannot_offline_repay_banks")
    private List<String> cannotOfflineRepayBanks = ImmutableList.of(BankEnum.AJXT.name());

    @ConfElement(name = "accountingoperation_loanmgr_page_config")
    private String loanmgrPageConfig;

    @ConfElement(name = "accountingoperation_not_notice_bank_planNo_List")
    private List<String> notNoticeBankPlanNoList = Lists.newArrayList();

    @ConfElement(name = "accountingoperation_offline_repay_need_notice_banks")
    private List<String> offlineRepayNeedNoticeBanks;

    @ConfElement(name = "accountingoperation_offline_repay_process_paused_limit")
    private Integer offlineRepayProcessPausedLimit = 20;

    @ConfElement(name = "accountingoperation_offline_repay_process_exception_limit")
    private Integer offlineRepayProcessExceptionLimit = 20;

    @ConfElement(name = "accountingoperation_pipeline_job_config")
    private PipelineJobConfigBo pipelineJobConfigBo;

    /**
     * 配置 createProcess 请求调用 flowengine 超时时间
     */
    @ConfElement(name = "accountingoperation_flowengine_create_process_http_timeout")
    private Map<String, Integer> flowEngineCreateProcessHttpTimeout;

    @ConfElement(name = "accountingoperation_accountingoperationmgr_page_config")
    private String accountingoperationmgrPageConfig;
    /**
     * 临时配置，可直接通过部分还款检查的分期号
     */
    @ConfElement(name = "accountingoperation_temp_pass_plan_no_list")
    private List<String> tempPassPlanNoList;

    /*
     * accountingoperation线下还款消费者接受入账开关，默认1开启
     * */
    @ConfElement(name = "accountingoperation_offline_consumer_queue_switch")
    private Integer offlineConsumerQueueSwitch = 1;

    /**
     * mock开关 1,开
     */
    @ConfElement(name = "accountingoperation_primary_role_mock_flag")
    private Integer primaryRoleMockFlag;

    /*
     * bankGateWay开关及配置
     * */
    @ConfElement(name = "accountingoperation_bankgateway_mock_flag")
    private Map<String, Object> bankgatewayMockFlag;
    /**
     * 重建订单时是否调减手续费
     */
    @ConfElement(name = "accountingoperation_down_fee_flag")
    private Integer rebuildOrderDownFee = 0;

    @ConfElement(name = "accountingoperation_edit_map_desc")
    private Map<String, String> editMapDesc;

    @ConfElement(name = "accountingoperation_adjust_customer_limit")
    private Integer rebuildOrderAdjustCustomerLimit = 0;

    /**
     * 是否全补建订单开关
     */
    @ConfElement(name = "accountingoperation_create_fail_order")
    private Integer createFailOrder = 0;

    /**
     * 需要去bankgateway查询卡
     */
    @ConfElement(name = "loanproduct_card_call_bankgateway_bank_list")
    private List<String> cardCallBankgatewaybanks;

    /**
     * 不允许人工扣款的资方
     */
    @ConfElement(name = "not_allow_manual_deduct_bank")
    private List<String> notAllowManualDeductBank;

    /**
     * 海尔消金可提前结清当日时间范围
     */
    @ConfElement(name = "haierdocking_early_settle_time_period")
    private EarlySettleTimePeriodConf earlySettleTimePeriodConf = EarlySettleTimePeriodConf.builder().beginHour(10).endHour(16).build();

    /**
     * 海尔消金多期提前还款，还款日前多少日不允许还款
     */
    @ConfElement(name = "haierdocking_repay_limit_day")
    private Integer repayLimitDay = 1;

    /**
     * 海尔单期提前还款,可提前天数限制
     */
    @ConfElement(name = "haierdocking_sign_repay_limit")
    private Integer signRepayLimit = 5;

    /**
     * 海尔资方最后一期提前结清开关，0-关闭，1-打开
     */
    @ConfElement(name = "haierdocking_last_stage_early_config_switch")
    private Integer lastStageEarlySettleConfigSwitch = 0;

    /**
     * 最后一期可提前结清的订单号，海尔可以最后一期提前结清的订单，此配置内的订单可做灰度测试
     */
    @ConfElement(name = "haierdocking_last_stage_early_stage_order_no")
    private List<String> lastStageEarlySettleStageOrderNos = Lists.newArrayList();

    /**
     * 线下还款工单通用配置
     */
    @ConfElement(name = "offline_repay_common_config")
    private Map<String, Object> offlineRepayCommonConfig = Maps.newHashMap();

    /**
     * 海尔提前结清试算接口
     */
    @ConfElement(name = "accountingoperation_early_settle_trial_mock")
    private EarlySettleTrialMock earlySettleTrailMock;

    /**
     * 海尔提前结清试算开关
     */
    @ConfElement(name = "accountingoperation_haier_early_settle_trial_switch")
    private Integer haiErEarlySettleTrialSwitch = 0;

    /**
     * 通用工单共用配置
     */
    @ConfElement(name = "accountingoperatioin_common_work_order")
    private JSONObject commonWorkOrder;

    /**
     * 人工扣款有最终状态时发送结果消息开关，1-打开，0-关闭
     */
    @ConfElement(name = "accountingoperation_send_manual_deduction_result_msg_switch")
    private Integer sendManualDeductionResultMsgSwitch = 0;

    @ConfElement(name = "loan_bt_biz_types")
    private List<String> btBusinessTypes;

    @ConfElement(name = "loan_business_types_desc_map")
    private Map<String, String> businessTypesDescMap = ImmutableMap.
            of(BusinessTypeEnum.CREDIT_TRANSACTION.toString(), "还呗白条",
                    BusinessTypeEnum.CASH.toString(), "现金贷",
                    BusinessTypeEnum.HUGE_LOAN.toString(), "还享贷",
                    BusinessTypeEnum.JXD.toString(), "快鱼分期");

    /**
     * 不支持部分扣款资方
     */
    @ConfElement(name = "accountingoperatioin_no_support_part_deduction_funds")
    private List<String> noSupportPartDeductionFunds;

    /**
     * 退汇处理
     */
    @ConfElement(name = ConfigContextConts.ACCOUNTING_PROCESS_CONFIG)
    private Map<String, AccountingProcess> accountingProcess;

    /**
     * 退汇处理
     */
    @ConfElement(name = ConfigContextConts.FUNDS_PARTNER_CONFIG)
    private Map<String, FundsPartner> fundsPartnerConfig;

    /**
     * 还款规则
     */
    @ConfElement(name = ConfigContextConts.REPAY_RULE_CONFIG)
    private Map<String, RepayRule> repayRule;

    /**
     * 还款规则
     */
    @ConfElement(name = "accountingoperatioin_manual_common_config")
    private Map<String, Object> manualCommonConfig;

    /**
     * 不准调手续费银行
     */
    @ConfElement(name = "accountingoperatioin_not_fee_allow_adjust_banks")
    private List<String> notFeeAllowAdjustBanks = ImmutableList.of(BankEnum.NOAH.name());

    /**
     * 不准调账的银行
     */
    @ConfElement(name = "accountingoperatioin_not_allow_adjust_banks")
    private List<String> notAllowAdjustBanks;

    /**
     * 代偿前不准调手续费银行
     */
    @ConfElement(name = "accountingoperatioin_not_fee_allow_adjust_before_compensate_banks")
    private List<String> notFeeAllowAdjustBeforeCompensateBanks = ImmutableList.of(BankEnum.FENGJR_HEAVY.name());

    /**
     * 调账工单配置
     */
    @ConfElement(name = "accountingoperatioin_account_adjust_config")
    private Map<String, Object> accountAdjustConfig;

    /**
     * 退汇工单相关配置
     */
    @ConfElement(name = "accountingoperatioin_remittance_config")
    private Map<String, Object> remittanceConfig;

    /**
     * 打标工单相关配置
     */
    @ConfElement(name = "accountingoperatioin_tag_config")
    private Map<String, Object> tagConfig;

    /**
     * 退汇工单docking支持bank配置
     */
    @ConfElement(name = "accountingoperatioin_remittance_allow_bank")
    private List<String> remittanceDockingAllowBanks = Lists.newArrayList();

    /**
     * 退汇工单loan支持bank配置(必须包含docking的配置)
     */
    @ConfElement(name = "accountingoperatioin_remittance_loan_allow_bank")
    private List<String> remittanceLoanAllowBanks = Lists.newArrayList();

    /**
     * 还款入账job，灰度开关
     */
    @ConfElement(name = "accountingoperatioin_fix_order_income_data")
    private List<String> fixOrderIncomeDataGray = Lists.newArrayList("colse");

    @ConfElement(name = "accountingoperatioin_fix_order_income_data_bank")
    private List<String> fixOrderIncomeDataBankGray = Lists.newArrayList();


    @ConfElement(name = "accountingoperatioin_orderInfo_filter_switch")
    private Integer orderInfoFilterSwitch;

    @ConfElement(name = "accountingoperatioin_job_tag_batch_cfg")
    private Map<String, Integer> joTagBatchCfg = ImmutableMap.of("fetchSize", 2, "threadNum", 5, "partitionSize", 1);

    @ConfElement(name = "accountingoperatioin_ky_tag_content")
    private String kyTagContent = "001";

    /**
     * 灰度路由规则配置
     */
    @ConfElement(name = "repayengine_gray_route_use_bizflow")
    private Map<String, Object> grayRouteUseBizFlow;

    /**
     * 灰度路由，打印资金方日志开关
     */
    @ConfElement(name = "repayengine_gray_route_print_funding_conf")
    private Boolean grayRoutePrintFundingConf = Boolean.FALSE;

    /**
     * 灰度路由，ao方控制的路由规则
     */
    @ConfElement(name = "accountingoperation_manual_gray_trial")
    private Map<String, Object> manualGrayTrial;

    /**
     * 灰度路由全走新或全走旧
     * 这个一般情况用不到，线上可以不配
     */
    @ConfElement(name = "repayengine_gray_route_map")
    private Map<String, Integer> grayRouteMap = new HashMap<String, Integer>() {
        {
            put(Constants.GRAY_ROUTE_OLD_ALL, 0);
            put(Constants.GRAY_ROUTE_NEW_ALL, 0);
        }
    };

    @ConfElement(name = "accountingoperatioin_tag_batch_cfg")
    private Map<String, Object> tagBatchConfig = ImmutableMap.of("uploadSize", 20000, "queryBatchSize", 500, "batchTagSize", 100);

    @ConfElement(name = "accountingoperatioin_tag_template_cfg")
    private Map<String, TemplateFileBo> tagTemplateConfig;

    /**
     * 算费配置V2
     */
    @ConfElement(name = ConfigContextConts.CALFEE_CONFIG_CONFIG_V2)
    private Map<String, CalfeeConfigV2> calfeeConfigV2Map = new HashMap<>();


    /**
     * 退款相关配置
     */
    @ConfElement(name = "accountingoperatioin_refund_config")
    private RefundConfigBo refundConfig;

    @ConfElement(name = "repayengine_gray_route_use_bizflow")
    private OfflineRepayGrayConfigBo offlineRepayGrayConfigBo = new OfflineRepayGrayConfigBo();

    @ConfElement(name = "accountingoperation_offline_repay_need_notice_banks_gray")
    private List<String> offlineRepayNeedNoticeBanksGray;

    @ConfElement(name = "accountingoperation_abs_upload_config")
    private ABSConfigBo aoABSUploadConfig;

    @ConfElement(name = "accountingoperation_recreate_config")
    private RecreateConfigBo recreateConfigBo = new RecreateConfigBo();

    @ConfElement(name = "accountingoperatioin_file_template_cfg")
    private Map<String, TemplateFileBo> fileTemplateConfig;

    @ConfElement(name = "accountingoperatioin_refund_compensate_to_loan")
    private List<String> refundCompensateToLoanList;

    @ConfElement(name = "recovery_limit_way_config")
    private Boolean recoveryLimitWayConfig = false;

    @ConfElement(name = "accountingoperatioin_manual_deduction_check_banks_config")
    private List<String> manualDeductionCheckBanks;

    @ConfElement(name = "accountingoperatioin_offline_repay_check_business_type")
    private Boolean offlineRepayCheckBusinessType = false;

    @ConfElement(name = "accountingoperatioin_fun_switch_smart_gray_config")
    private FunSwitchSmartGrayConfig funSwitchSmartGrayConfig;

    @ConfElement(name = "accountingoperatioin_offline_repay_call_RE__banks_gray")
    private List<String> offlineRepayCallReBanks = Lists.newArrayList();

    @ConfElement(name = "accountingoperatioin_reconciliation_excel_max_size")
    private Integer reconciliationExcelMaxSize = 10000;

    @ConfElement(name = "accountingoperatioin_offline_repay_call_loan_order_gray")
    private List<String> offlineRepayCallLoanOrderGray = Lists.newArrayList();

    @ConfElement(name = "accountingoperation_refund_trial_v2_switch")
    private Integer refundTrialV2Switch = 0;

    @ConfElement(name = "charge_up_work_order_config")
    private Map<String, Object> chargeUpWorkOrderConfig = Maps.newHashMap();

    @ConfElement(name = "charge_off_work_order_config")
    private Map<String, Object> chargeOffWorkOrderConfig = Maps.newHashMap();

    @ConfElement(name = "over_flow_payment_reincome_push_days")
    private Integer reIncomePushBeforeDays = 365;

    @ConfElement(name = "AccountRegulation")
    private Map<String, AccountRegulation> accountRegulationMap;

    @ConfElement(name = "offline_repay_approved_query_order_way_switch")
    private Boolean approvedQueryOrderWaySwitch = true;

    @ConfElement(name = "get_CMB_flow_config")
    private Map<String, Object> getCMBFlowConfig  = Maps.newHashMap();


    @ConfElement(name = "ao_asset_channel_sysNo_mapping")
    private Map<String, AssetChannelMappingBo> assetChannelSysNoMapping  = Maps.newHashMap();

    /**
     * 分期调整成分顺序.
     */
    @ConfElement(name = "repay_reserve_component_order")
    private List<ComponentsEnum> repayReserveComponents = Lists.newArrayList(ComponentsEnum.INTEREST,
        ComponentsEnum.LATE_FEE, ComponentsEnum.WARRANTY_FEE,ComponentsEnum.FEE);


    /**
     * 线下还款配置
     */
    @ConfElement(name = "repay_reserve_config")
    private RepayReserveConfigBo repayReserveConfigBo = new RepayReserveConfigBo();

    /**
     * 人工扣款配置
     */
    @ConfElement(name = "manual_deduct_config")
    private ManualDeductConfigBo manualDeductConfigBo = new ManualDeductConfigBo();

    @ConfElement(name = "ao_charge_trans_cfg")
    private Map<String, Integer> chargeTransCfg = ImmutableMap.of("reIncomeDays", 365, "fetchTagCount", 500,"fetchPushCount", 200,"partitionSize",200);
    /**
     * feecalculator 配置
     */
    @ConfElement(name = "early_settle_trial_Bank_config")
    private List<String> earlySettleTrialBankConfig = new ArrayList<>();

    /**
     * 渠道
     */
    @ConfElement(name = "channelcore_channel_params")
    private Map<String, Map<String, String>> channelParamsMap = new HashMap<>();

    @ConfElement(name = "query_amount_cache_time")
    private int queryAmountRedisCacheTime= 600;

    /**
     * 挂销账配置
     */
    @ConfElement(name = "charge_up_config")
    private ChargeUpConfigBo chargeUpConfigBo = new ChargeUpConfigBo();

    /**
     * 人工扣款灰度配置
     */
    @ConfElement(name = "manual_deduct_submit_v2_config")
    private ManualDeductSubmitV2Config manualDeductV2 = new ManualDeductSubmitV2Config();

    /**
     * 标签结果展示配置
     */
    @ConfElement(name = "tag_submit_result_config")
    private TagSubmitResultConfig tagSubmitResultConfig = new TagSubmitResultConfig();

    /**
     * 动态配置Excel表头
     */
    @ConfElement(name = "ao_dynamic_conf_column")
    private List<DynamicColumnConfig> dynamicColumnConfigs = new ArrayList<>();

    /**
     * 事件上报配置
     */
    @ConfElement(name = "ao_event_send_config")
    private EventSendConfigBo eventSendConfig = new EventSendConfigBo();

    /**
     * bizflow1.5版本升级
     */
    @ConfElement(name = "ao_bizflow_version_up_gray_config")
    private List<BizFlowVersionUpGrayConfigBo> versionUpGrayConfigBo = new ArrayList<>();

    /**
     * 灵活还款调账白名单
     */
    @ConfElement(name = "ao_free_repay_adjust_white_list")
    private List<String> freeRepayAdjustWhiteList = new ArrayList<>();

    /**
     * 调账返现白名单
     */
    @ConfElement(name = "rebate_adjust_white_list")
    private List<String> rebateAdjustWhiteList = Lists.newArrayList("系统异常");

    /**
     * 预约还款他人代还控制
     */
    @ConfElement(name = "ao_reserve_repay_control_config")
    private ReserveRepayControlConfigBo reserveRepayControlConfig = new ReserveRepayControlConfigBo();

    /**
     * payment退款bizcode配置
     */
    @ConfElement(name = "ao_refund_merchpay_v2_bizcode_config")
    private Map<String, String> refundBizCodeMap = new HashMap<>();

    /**
     * * 补偿退款订单号资金包映射
     */
    @ConfElement(name = "ao_refund_orderNo_assetId_mapping")
    private Map<String, String> refundOrderNoAssetIdMapping = new HashMap<>();

    /**
     * 管控状态配置
     */
    @ConfElement(name = "ao_control_type_enum_config")
    private List<String> controlTypeEnumsConfig = new ArrayList<>();

    /**
     * 部门分组判断
     */
    @ConfElement(name = "ao_operator_group_config")
    private List<OperatorGroupConfigBo> operatorGroup = new ArrayList<>();

    /**
     * 线下还款预约迁移配置
     * loancore功能迁移到AO
     */
    @ConfElement(name = "ao_offline_repay_reserve_migrate_config")
    private ReserveFlowMigrateConfigBo reserveFlowMigrateConfig = new ReserveFlowMigrateConfigBo();

    /**
     * 第一阶段双写灰度
     */
    @ConfElement(name = "ao_offline_repay_reserve_gray_config")
    private ReserveFlowMigrateConfigBo reserveFlowGrayConfig = new ReserveFlowMigrateConfigBo();

    /**
     * 人工扣款时间段限定开关
     */
    @ConfElement(name = "ao_check_manual_deduct_time_config")
    private Boolean checkManualDeductTimeSwitch = false;

    /**
     * ares一键扣款灰度开关
     */
    @ConfElement(name = "ares_manual_deduct_submit_v2_config")
    private CommonGraySwitchConfigBo aresManualDeductV2GraySwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     * ares一键扣款灰度开关
     */
    @ConfElement(name = "ares_manual_deduct_submit_v3_config")
    private CommonGraySwitchConfigBo aresManualDeductV3GraySwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     * bizflow配置
     */
    @ConfElement(name = "accountingoperation_bizFlow_config")
    private Map<String, BizFlowConfig> bizFlowConfigs = new HashMap();

    /**
     * 多场景打包试算bizflow灰度配置（repayengine配置）
     * key:
     * - STAGE：分期制
     * - BILL：账期制
     * value:uid前缀集合
     */
    @ConfElement(name = "repayengine_gray_new_bizflow_uid_conf")
    private Map<String, List<String>> reBizFlowGrayConfigByUid = Maps.newHashMap();


    /**
     * API渠道
     */
    @ConfElement(name = "channelcore_repay_request_source")
    private List<String> apiChannels = Lists.newArrayList();

    /**
     * API渠道绑卡再次确认开关
     */
    @ConfElement(name = "autodeduct_api_card_check")
    private Integer apiCardCheck = 0;

    /**
     * ares一键扣款灰度开关
     */
    @ConfElement(name = "check_adjust_amount_config")
    private CommonGraySwitchConfigBo checkAdjustAmountGraySwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     * 灰度落失败数据
     */
    @ConfElement(name = "write_fail_data_gray_switch_config")
    private CommonGraySwitchConfigBo writeFailDataGraySwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     * 灰度落失败描述
     */
    @ConfElement(name = "write_fail_data_describe_gray_switch_config_bo")
    private CommonGraySwitchConfigBo writeFailDescribeGraySwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     * 资金归集配置
     */
    @ConfElement(name = "accountingoperation_fund_collect_config")
    private FundCollectConfig fundCollectConfig = new FundCollectConfig();

    /**
     * 客户中心迁移开关_person
     */
    @ConfElement(name = "customer_person_sdk_change_switch")
    private CommonGraySwitchConfigBo customerPersonSdkChangeSwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     * 客户中心迁移开关_卡
     */
    @ConfElement(name = "customer_card_sdk_change_switch")
    private CommonGraySwitchConfigBo customerCardSdkChangeSwitchConfigBo = new CommonGraySwitchConfigBo();

    /**
     *切换sdk开关
     */
    @ConfElement(name = "check_sdk_switch_config")
    private CommonGraySwitchConfigBo checkSDKSwitch = new CommonGraySwitchConfigBo();

    /**
     *切换sdk开关
     */
    @ConfElement(name = "not_query_limit_switch")
    private CommonGraySwitchConfigBo notQueryLimitSwitch = new CommonGraySwitchConfigBo();
    /**
     *重建订单不走loan开关
     */
    @ConfElement(name = "create_order_not_through_loan")
    private CommonGraySwitchConfigBo createOrderNotThroughLoanSwitch = new CommonGraySwitchConfigBo();


    /**
     *切换流水使用新流程开关
     */
    @ConfElement(name = "match_charge_up_log_switch")
    private CommonGraySwitchConfigBo matchChargeUpLogSwitch = new CommonGraySwitchConfigBo();

    /**
     *切换还款冲销流水使用新流程开关
     */
    @ConfElement(name = "repay_reverse_new_Switch")
    private CommonGraySwitchConfigBo repayReverseNewSwitch = new CommonGraySwitchConfigBo();

    /**
     * 查询非终态工单时间范围
     * 单位：天
     */
    @ConfElement(name = "ao_query_un_finish_work_order_before_day")
    private Integer queryBeforeDay = 7;

    /**
     * 查询非终态工单时间范围
     * 单位：天
     */
    @ConfElement(name = "accountingoperation_batch_adjust_param")
    private String batchAdjustParam;

    /**
     * 销账流水对账开关
     */
    @ConfElement(name = "charge_off_log_recon_switch")
    private Boolean chargeOffLogReconSwitch = false;

    /**
     * 开票信息查询 OneService API_ID 配置
     * jointApiId: 联合贷订单查询API
     * nonJointApiId: 非联合贷订单查询API
     */
    @ConfElement(name = "accountingoperation_query_oneservice_config")
    private QueryOneServiceConfig queryOneServiceConfig = new QueryOneServiceConfig();

    /**
     * 开票校验特殊规则配置
     */
    @ConfElement(name = "accountingoperation_invoice_special_rule_config")
    private InvoiceSpecialRuleConfigBo invoiceSpecialRuleConfig = new InvoiceSpecialRuleConfigBo();

}

