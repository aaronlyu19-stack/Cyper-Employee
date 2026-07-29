package cn.caijiajia.repayfront.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.repayfront.configuration.dto.*;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchWithUidGrayConfig;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class Configs {

    //--------- 资金配置中心 ---------

    /**
     * 资金方定义的不允许还款规则(不需要配置)
     */
    @ConfElement(name = "RepayRule")
    private Map<String, RepayRule> repayRuleMap;

    /**
     * 调用资金配置中心获取提前结清规则
     */
    @ConfElement(name = ConfigContextConts.ACCOUNTING_PROCESS_CONFIG)
    private Map<String, AccountingProcess> accountingProcess;

    /**
     * 资金方定义的不允许还款规则(不需要配置)
     */
    @ConfElement(name = "LendRule")
    private Map<String, LendRule> lendRuleMap;

    /**
     * 资金方属性判断 (不需要配置)
     * 数据Map<FundsPartner.bankCode-FundsPartner.assetId, FundsPartner>>
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerConfig;

    //---------  系统配置  ---------

    /**
     * 统一灰度开关
     */
    @ConfElement(name = "repayfront_fun_gray_switch")
    private FunSwitchWithUidGrayConfig funGraySwitch;

    @ConfElement(name = "repayfront_fun_smart_switch")
    private FunSwitchSmartGrayConfig funSmartGraySwitch;

    /**
     * 还款黑暗期 （需要配置，依赖loanproduct）
     */
    @ConfElement(name = "loanproduct_darkPeriod")
    private Map<String, Map<String, DarkPeriodConfig>> darkPeriodConfig;

    /**
     * 停机维护时间（需要配置，直接在repayfront配置）
     */
    @ConfElement(name = "repayfront_service_unavailability_time")
    private ServiceUnAvailability unavailableRepayTime;

    /**
     * 不允许打包一起还款的资金方 (需要配置,依赖funconfig)
     */
    @ConfElement(name = "fundconfig_not_package_repay")
    private NotPackageRepayConfig notPackageRepayConfig;

    /**
     * 允许打包一起还款的资金包 (需要配置,依赖funconfig)
     */
    @ConfElement(name = "repayfront_package_repay_supported_assetId_list")
    private List<String> packageRepaySupportedAssetIdList = Lists.newArrayList("FOCUS_LOAN");

    /**
     * 不能还款话术配置，大部分通过errorcode,前端自己设置话术，特殊的设置在里面，后端返回
     */
    @ConfElement(name = "repayfront_not_support_repay_msg")
    private Map<String, NotSupportRepayMsg> notSupportRepayMsgMap;

    /**
     * 还款灰度，uidList
     */
    @ConfElement(name = "repayfront_no_check_uid_list")
    private List<String> noCheckUidList;

    /**
     * BPM相关配置
     */
    @ConfElement(name = "repayfront_bpm_config")
    private BpmConfig bpmConfig;

    @ConfElement(name = "repayfront_getStageOrder_focusLoanCore")
    private Map<String, Boolean> getStageOrderByfocusLoanCore;

    @ConfElement(name = "repayfront_getStageOrder_loanCore")
    private Map<String, Boolean> getStageOrderByLoanCore;


    @ConfElement(name = "repayengine_repay_trial_v3_white_assetId_list")
    private List<String> aliPaySdkBattleAssetIdList = Lists.newArrayList();

    /**
     * 债转/结清标签及结果映射配置
     */
    @ConfElement(name = "repayfront_claim_pay_off_result_mapping")
    private Map<String, ClaimPayoffKeyResultMapping> featureHubKeyMap = Maps.newHashMap();

    /**
     * 线上还款检查访问即时标签的灰度配置
     */
    @ConfElement(name = "repayfront_use_featurehub_online_gray_config")
    private UseFeatureHubOnlineCheckGrayConfig useFeatureHubOnlineCheckGrayConfig;

    /**
     * 是否打开支付宝检查
     */
    @ConfElement(name = "repayfront_open_alipay_check")
    private Boolean openAlipayCheck = false;


    /**
     * 查询默认卡灰度，uidList
     */
    @ConfElement(name = "repayfront_query_default_card_gray_uid")
    private List<String> queryDefaultCardGrayUidList = Lists.newArrayList();



    /**
     * bizflow流程key，新版本1.5不支持自定义。测试、生产会不同
     */
    @ConfElement(name = "repayfront_bizflow_bizKey_conf")
    private Map<String, String> bizFlowBizKeyConf = new HashMap<>();



    /**
     * 主动唤醒异步主流程开关配置，1.5新版本BizFlow迁移过程需要。迁移完成后直接打开
     */
    @ConfElement(name = "repayfront_manual_notify_flow_conf")
    private Boolean manualNotifyFlowConf = Boolean.FALSE;

    /**
     * 还款审核规则变更迁移新流程开关
     */
    @ConfElement(name = "repayfront_audit_policy_update_flow_conf")
    private Boolean auditPolicyUpdateFlowConf = Boolean.FALSE;

    /**
     * 提前结清预审核自动通过订单业务类型列表
     */
    @ConfElement(name = "repayfront_audit_auto_pass_business_type_list")
    private List<String> auditAutoPassBusinessType = Lists.newArrayList();

    /**
     * 还款黑暗期新校验逻辑灰度uid配置。
     */
    @ConfElement(name = "repayfront_new_check_dark_gary_uid_conf")
    private List<String> newCheckDarkGrayUidConf = Lists.newArrayList();

    /**
     * API资产包配置。key：渠道，value：资金包
     */
    @ConfElement(name = "channelcore_api_config_map")
    private Map<String, String> channelcoreApiConfigMap = new HashMap<>();


    /**
     * DCP 提前还当期灰度配置。
     */
    @ConfElement(name = "dcp_early_repay_curr_plan_gary_uid_conf")
    private List<String> dcpEarlyRepayCurrPlanGrayUidConf = Lists.newArrayList();

    /**
     * 还款置灰模式配置
     */
    @ConfElement(name = "repayfront_gray_check_mode_conf")
    private GrayCheckModeConfig grayCheckModeConfig = new GrayCheckModeConfig();

    /**
     * 资金通用灰度配置
     */
    @ConfElement(name = "fundcore_standard_business_gray_banks")
    private JSONObject fundStandardBusinessGray = new JSONObject();

    /**
     * 还款规则切换账务车间配置
     */
    @ConfElement(name = "repayfront_repay_rule_switch_accounting_conf")
    private RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = new RepayRuleSwitchAccountingConfig();

    /**
     * 还款规则切换资金新配置
     */
    @ConfElement(name = "repayfront_repay_rule_switch_fund_new_conf")
    private RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = new RepayRuleSwitchFundNewConfig();

    /**
     * 针对国民信托、西藏信托对客打开提前还当期功能灰度验证
     */
    @ConfElement(name = "feecalculator_order_early_repay_gray_asset_id")
    private Map<String, List<String>> feecalculatorOrderEarlyRepayGrayAssetId = new HashMap<>();

    /**
     * 已对资结清资金包等不再迁移到资金还款配置(新)
     */
    @ConfElement(name = "repayfront_skip_fundcore_repay_check_asset")
    private List<String> skipFundStandardRepayCheckGray = Lists.newArrayList();

    /**
     * 账务车间添加三个新配置开关
     * CLOSE  关闭
     * OPEN  打开
     */
    @ConfElement(name = "repayfront_new_check_accounting_conf")
    private String newCheckAccountConf = "CLOSE";


    /**
     * 还款新规则校验逻辑灰度配置，by 资金包 + uid前n位
     */
    @ConfElement(name = "change_new_rule_gray_asset_id_and_uid")
    private Map<String, List<String>> changeNewRuleGrayUidConf = new HashMap<>();


    /**
     * 迁移特征平台灰度uid配置。
     */
    @ConfElement(name = "repayfront_feature_query_gray_uid_conf")
    private List<String> featureQueryGrayUidConf = Lists.newArrayList();

    /**
     * 获取用户最大逾期状态，接口迁移灰度配置。
     */
    @ConfElement(name = "repayfront_max_exceed_status_gray_uid_conf")
    private List<String> maxExceedStatusGrayUidConf = Lists.newArrayList();

    /**
     * 预审规则配置化灰度配置
     */
    @ConfElement(name = "repayfront_pre_audit_policy_gray_config")
    private PreAuditPolicyGrayConfig preAuditPolicyGrayConfig = new PreAuditPolicyGrayConfig();

}
