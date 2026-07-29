package cn.caijiajia.repayengine.service.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.AccountingProcessConst;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.FunSwitchWithUidGrayConfig;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.PointEnum;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RefundScene;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.vo.DeductAmtTypeConfigVo;
import cn.caijiajia.repayengine.domain.bo.NotFullWithholdConfig;
import cn.caijiajia.repayengine.domain.bo.common.BankCategoryConfig;
import cn.caijiajia.repayengine.service.configuration.bo.*;
import cn.caijiajia.repayengine.service.configuration.service.loantag.dto.LoanStagePlanTagConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRoute;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.sunline.cls.param.def.ProductGroup;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 还款引擎业务配置集合，统一承载 Apollo 配置项并提供服务层读取入口。
 *
 * @author lujie
 * @date 2019-08-26 14:56:30
 */
@AppConf
@Getter
public class Configs {

    /**
     * 本地还款渠道决策配置
     */
    @ConfElement(name = "repayengine_local_repay_channel_decision_config")
    private RepayEngineLocalRepayChannelDecisionConfig repayEngineLocalRepayChannelDecisionConfig;

    @ConfElement(name = "repayengine_message_exchange_rate_limiter_config")
    private Map<String, Integer> messageExchangeRateLimiterConfig;

    @ConfElement(name = "repayengine_repay_desc_mapping_config")
    private Map<String, String> repayDescMappingConfig = new HashMap<String, String>() {
        {
            put("业务流执行process用户主动设置状态为ERROR", "");
            put("业务流执行process用户主动设置状态为PAUSED", "");
            put("还款申请提交失败-还款提交异常", "");
        }
    };

    @ConfElement(name = "repayengine_repay_date_mock_config")
    private Map<String, String> repayDateMockConfig = new HashMap<String, String>() {
        {
        }
    };

    @ConfElement(name = "max_event_handle_times_on_failed")
    private Integer maxEventHandleTimesOnFailed = 5;

    /**
     * 标签匹配配置
     */
    @ConfElement(name = "repayengine_common_tag_match_config")
    private LoanStagePlanTagConfig loanStagePlanTagConfig;

    /**
     * DCP配置
     */
    @ConfElement(name = "repayengine_dcp_config")
    private RepayEngineDcpConfig repayEngineDcpConfig;

    /**
     * api渠道进件
     */
    @ConfElement(name = "autodeduct_api_channel_bt_order")
    private List<String> autodeductApiChannleBTOrder;

    @ConfElement(name = "max_event_handle_counter_per_execute")
    private Integer maxEventHandleCounterPerExecute = 500;

    @ConfElement(name = "repayengine_refund_interval_days")
    private Integer refundIntervalDays;

    @ConfElement(name = "next_event_handle_time_interval_seconds")
    private Integer nextEventHandleTimeInterval = 180;
    /**
     * 需要按订单还款的银行渠道列表
     */
    @ConfElement(name = "loanproduct_split_orders_bank_list")
    private List<String> splitOrdersBanks;

    /**
     * 无银行卡支付时跳过担保费校验，如微信支付一笔扣的时候跳过担保费的检验
     */
    @ConfElement(name = "repayengine_no_card_repay_skip_check_warrayfee_banks")
    private List<String> noCardRepaySkipCheckWarrayfeeBanks;

    /**
     * 扣款单操作时间保存时间 单位小时
     */
    @ConfElement(name = "repayengine_deduct_operation_save_time")
    private Integer deductOperationSaveTime = 24;

    /**
     * 快鱼分期开关，后期验证后可删除
     */
    @ConfElement(name = "repayengine_kuaiyu_switch")
    private Boolean kuaiyuBusinessSwitch = Boolean.FALSE;

    /**
     * 还享花分期批量查询性能优化开关
     */
    @ConfElement(name = "repayengine_stageplan_query_optimized_switch")
    private Boolean stagePlanQueryOptimizedSwitch = Boolean.TRUE;

    /**
     * 新还款提交支持随借随还业务开关，后期验证后可删除
     */
    @ConfElement(name = "repayengine_repay_any_switch")
    private Boolean repayAnySwitch = Boolean.FALSE;

    /**
     * 资金方属性判断 (不需要配置) 数据Map<FundsPartner.bankCode-FundsPartner.assetId, FundsPartner>>
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerConfig;

    /**
     * 调用资金配置中心获取提前结清规则
     */
    @ConfElement(name = ConfigContextConts.ACCOUNTING_PROCESS_CONFIG)
    private Map<String, AccountingProcess> accountingProcess;

    /**
     * 轻重资产资方配置
     */
    @ConfElement(name = "loan_asset_banks")
    private BankCategoryConfig bankCategoryConfig;

    /**
     * 轻重资产资方配置
     */
    @ConfElement(name = "repayengine_heacy_asset_flow_v3")
    private Boolean heavyAssetFlowV3 = Boolean.FALSE;

    /**
     * bizflow 灰度规则
     */
    @ConfElement(name = "repayengine_heavy_asset_by_uid_flow_v3")
    private Map<String, Object> heavyAssetAndUidFlowV3 = new HashMap<String, Object>() {
        {
            put("switchStatus", Boolean.FALSE.toString());
            put("uidPreFix", Lists.newArrayList());
        }
    };

    /**
     * 提前结清时才能调用资方提前结清试算接口的资方
     */
    @ConfElement(name = "repayengine_early_settle_fundcore_trial_bank")
    private List<String> fundcoreRepayTrialByEarlySettle = Lists.newArrayList(BankEnum.HAIER.name());

    /**
     * 轻资产使用 bizflow 灰度规则
     */
    @ConfElement(name = "repayengine_light_asset_repay_use_bizflow")
    private Map<String, Object> lightAssetRepayApllyUseBizFlow = new HashMap<String, Object>() {
        {
            put("assetBank", new HashMap<String, List<String>>());
            put("repayWay", Lists.newArrayList(RepayWay.MANUAL_REPAY.name()));
            put("uidPreFix", Lists.newArrayList());
        }
    };

    /**
     * bizflow 灰度规则
     */
    @ConfElement(name = "repayengine_repay_apply_use_bizflow")
    private Map<String, List<String>> repayApllyUseBizFlow = new HashMap<String, List<String>>() {
        {
            put("assetBank", Lists.newArrayList());
            put("repayType", Lists.newArrayList(RepayType.BY_STAGE_PLAN.name()));
            put("repayWay", Lists.newArrayList(RepayWay.MANUAL_REPAY.name()));
            put("uidPreFix", Lists.newArrayList());
        }
    };


    /**
     * 轻资产额度迁移开关，后期验证后可删除
     */
    @ConfElement(name = "repayengine_sync_light_asset_limit_switch")
    private Boolean syncLightAssetLimitSwitch = Boolean.FALSE;

    /**
     * 发送消息线程休眠开关，后期验证后可删除
     */
    @ConfElement(name = "repayengine_send_message_thread_sleep_map")
    private Map<String, Object> sendMessageThreadSleepMap = new HashMap<String, Object>() {
        {
            put(Constant.THREAD_SLEEP_OPEN_SWITCH_KEY, Constant.THREAD_SLEEP_OPEN_SWITCH_DEFAULT);
            put(Constant.THREAD_SLEEP_TIME_KEY, Constant.THREAD_SLEEP_TIME);
        }
    };

    /**
     * 需要提前结清资方
     */
    @ConfElement(name = "repayengine_early_settle_fee_bank")
    private List<BankEnum> earlySettleFeeBank = Lists.newArrayList(BankEnum.BOSC_V2);

    @ConfElement(name = "loan_split_amount")
    private Map<String, Object> splitAmountRule;

    @ConfElement(name = "loanproduct_darkPeriod")
    private Map<BankEnum, Map<PointEnum, DarkPeriodConfig>> darkPeriodConfig;

    @ConfElement(name = "repayengine_repay_asset_bank")
    private AssetBankConfig assetBankConfig;

    @ConfElement(name = "repayengine_fun_gray_switch")
    private FunSwitchWithUidGrayConfig switchConfig;

    /**
     * 统一灰度开关-升级版，可以基于任何字符串灰度
     */
    @ConfElement(name = "repayengine_fun_smart_gray_switch")
    private FunSwitchSmartGrayConfig funSmartGraySwitch = new FunSwitchSmartGrayConfig();

    /**
     * 锁订单失败errorcode
     */
    @ConfElement(name = "repayengine_try_repay_plan_errorcode")
    private List<Integer> tryRepayPlanErrorCode = Lists.newArrayList(8920, 8964);

    /**
     * 有提前结清手续费的资方
     */
    @ConfElement(name = "repayengine_have_early_settle_fee_bank")
    private List<String> haveEarlySettleFeeBank = Lists.newArrayList(BankEnum.HAIER.name());

    /**
     * 轻资产允许调用资方试算的银行列表
     */
    @ConfElement(name = "repayengine_light_asset_no_fundcore_trial_bank")
    private List<String> lightAssetNoFundcoreTrialBank = Lists.newArrayList();


    @ConfElement(name = "repayengine_message_sender_switch_config")
    private List<String> messageSenderSwitch = Lists.newArrayList(RepayWay.MANUAL_REPAY.name());

    /**
     * 还款结果消息异步发送配置
     */
    @ConfElement(name = "${spring.application.name}_repay_result_msg_asyn_repay_ways")
    private List<String> repayResultMsgAsynRepayWays =
            Lists.newArrayList(RepayWay.AUTO_DEDUCT.name(), RepayWay.MANUAL_REPAY.name());

    /**
     * 还款结果消息异步发送uid前缀灰度配置
     * - 如果为空：全量走异步（保持现状）
     * - 如果不为空：只有命中前缀的uid走异步，其他走同步
     */
    @ConfElement(name = "${spring.application.name}_repay_result_msg_asyn_repay_uid")
    private List<String> repayResultMsgAsynRepayUids = Lists.newArrayList();

    /**
     * haier V2 时间范围 1.海尔V1无保费，放款日期 <20190326，年化费率23.99% 2.海尔V2有保费，20190326=<放款日期<20190703,年化费率35.99%
     * 3.海尔V3无担保费，0703=<放款日期，年化费率35.99%
     */
    @ConfElement(name = "loan_haier_v2_time_range")
    private Map<String, String> haierV2TimeRange =
            ImmutableMap.of("haierV2StartDate", "20190326", "haierV2EndDate", "20190703");

    /**
     * 没有提前结清手续费的bank
     */
    @ConfElement(name = "repayengine_no_early_settle_fee_bank")
    private List<String> noEarlySettleFeeBank = Lists.newArrayList(BankEnum.BOBCFC.name());


    /**
     * 引用payment配置
     */
    @ConfElement(name = "payment_pay_mgr_not_full_pay_withhold")
    private NotFullWithholdConfig notFullWithholdConfig;


    /**
     * 退款黑白名单
     */
    @ConfElement(name = "repayengine_black_white_roster")
    private Map<String, Map<String, List<String>>> blackAndWhiteRoster = Maps.newHashMap();

    /**
     * 退款时间段 要求是整数且前面小于后面
     */
    @ConfElement(name = "repayengine_refund_time")
    private String refundTime = "10,16";


    /**
     * 预估的每天返现金额，用于分阶段发出发现金额
     */
    @ConfElement(name = "estimated_total_refund_amt_cent_pper_hour")
    private Long estimatedTotalRefundAmountCentPerHour = 1000000L;

    /**
     * 退款成功后，通知loan开关
     */
    @ConfElement(name = "repayengine_refund_to_loan_switch")
    private Boolean refundToLoanSwitch = Boolean.FALSE;

    /**
     * 灰度路由全走新或全走旧 这个一般情况用不到，线上可以不配
     */
    @ConfElement(name = "repayengine_gray_route_map")
    private Map<String, Integer> grayRouteMap = new HashMap<String, Integer>() {
        {
            put(Constant.GRAY_ROUTE_OLD_ALL, 0);
            put(Constant.GRAY_ROUTE_NEW_ALL, 0);
        }
    };

    /**
     * 灰度路由规则配置
     */
    @ConfElement(name = "repayengine_gray_route_use_bizflow")
    private Map<String, Object> grayRouteUseBizFlow = new HashMap<String, Object>() {
        {
            put(GrayRoute.GRAY_ROUTE_ASSET_BANK, new HashMap<String, List<String>>());
            put(GrayRoute.GRAY_ROUTE_REPAY_TYPE, Lists.newArrayList(RepayType.BY_STAGE_PLAN.name()));
            put(GrayRoute.GRAY_ROUTE_REPAY_WAY, Lists.newArrayList(RepayWay.MANUAL_REPAY.name()));
        }
    };

    /**
     * repayengine内部使用，by资方基础配置，该配置只可基于开发修改，不可基于业务方修改
     */
    @ConfElement(name = "repayengine_asset_bank_config")
    private RepayEngineAssetBankConfig repayEngineAssetBankConfig;

    /**
     * 灰度路由，打印资金方日志开关
     */
    @ConfElement(name = "repayengine_gray_route_print_funding_conf")
    private Boolean grayRoutePrintFundingConf = Boolean.FALSE;

    /**
     * 灰度路由特殊资方配置 福祺华夏还款方式，支持主动还款，自动批扣，人工扣款
     */
    @ConfElement(name = "repayengine_gray_route_special_bank_for_pay_way")
    private Map<String, List<String>> grayRouteSpecialBankForPayWay = new HashMap<String, List<String>>() {
        {
            put(BankEnum.FUQIHXB.name(), Lists.newArrayList(RepayWay.AUTO_DEDUCT.name(), RepayWay.MANUAL_REPAY.name(),
                    RepayWay.MANUAL_DEDUCT.name()));
        }
    };

    /**
     * 随借随还资金配置中心挡板
     */
    @ConfElement(name = "repayengine_fund_conf_baffle_for_any_repay")
    private Map<String, HashMap<String, Object>> anyRepayFundConfigBaffle =
            new HashMap<String, HashMap<String, Object>>() {
                {
                    HashMap<String, Object> defaultCommonConfMap = new HashMap();
                    HashMap<String, Object> defaultBqdConfMap = new HashMap();
                    HashMap<String, Object> defaultFocusLoanConfMap = new HashMap();

                    defaultCommonConfMap.put(Constant.ANY_REPAY_FUND_CONF_DEFAULT_REFUND_FLAG, Boolean.FALSE.toString());
                    defaultCommonConfMap.put(Constant.ANY_REPAY_FUND_CONF_DEFAULT_REFUND_RULE,
                            AccountingProcessConst.REFUND_RULE_THROUGH_INTEREST);
                    // 退款金额下限-单位是元
                    defaultCommonConfMap.put(Constant.ANY_REPAY_FUND_CONF_MIN_REFUND_LIMIT, BigDecimal.valueOf(0.20));
                    defaultCommonConfMap.put(Constant.ANY_REPAY_FUND_CONF_DEFAULT_EARLY_SETTLE_FEE_FEE_RULE,
                            AccountingProcessConst.EARLY_SETTLE_BY_DAY);
                    defaultBqdConfMap.putAll(defaultCommonConfMap);
                    // 资方利率上限-单位是%
                    defaultBqdConfMap.put(Constant.ANY_REPAY_FUND_CONF_FUNDER_FEERATE_LIMIT, BigDecimal.valueOf(35.99));
                    defaultFocusLoanConfMap.putAll(defaultCommonConfMap);
                    // 资方利率上限-单位是%
                    defaultFocusLoanConfMap.put(Constant.ANY_REPAY_FUND_CONF_FUNDER_FEERATE_LIMIT, BigDecimal.valueOf(23.99));
                    put(BankEnum.FOCUS_LOAN.name(), defaultFocusLoanConfMap);
                    put(BankEnum.BQD.name(), defaultBqdConfMap);
                }
            };

    /**
     * 随借随还资金配置中心挡板
     */
    public Map<String, Object> fetchAnyRepayFundConfigByBank(String assertBank) {
        return this.anyRepayFundConfigBaffle.get(assertBank);
    }

    /**
     * 资方是否存在保费
     */
    @ConfElement(name = ConfigContextConts.LEND_RULE_CONFIG)
    private Map<String, LendRule> fundsLendRule = new HashMap<>();

    /**
     * 资金配置中心还款配置
     */
    @ConfElement(name = ConfigContextConts.REPAY_RULE_CONFIG)
    private Map<String, RepayRule> repayRule = new HashMap<>();

    /**
     * 资金配置中心新算费配置
     */
    @ConfElement(name = ConfigContextConts.CALFEE_CONFIG_CONFIG_V3)
    private Map<String, CalfeeConfigV2> fundConfCalfeeConfigV2 = new HashMap<>();

    /**
     * 不进行兜底扣款失败原因集合
     * 上次扣款失败原因包含集合中任一项都不进行兜底补扣
     * ["不足","充足"]
     */
    @ConfElement(name = "repayengine_not_deduct_fail_reason_list")
    private List<String> notDeductFailReasonList = Lists.newArrayList();

    /**
     * 刷新轻资产分期号开关 true 打开 false 默认关闭
     */
    @ConfElement(name = "repayengine_refresh_light_asset_stage")
    private Boolean refreshLightAssetStage = Boolean.FALSE;

    /**
     * vh3.0.0入账结果推送到结算新流程bankList，
     * 该列表中的bank。其repayengine_repay_asset_bank配置中pushIncomeResultToAs属性一定为true。
     */
    @ConfElement(name = "repayengine_push_income_result_bank_list")
    private List<String> repayPushIncomeResultBankList = Lists.newArrayList();

    /**
     * 扣款失败code与标准code转换配置项集合。
     * 可扩展使用。
     */
    @ConfElement(name = "deduct_error_code_config_item")
    private List<String> deductErrorCodeConfigItem;

    /**
     * 根据repayApplyNoList查询扣款单，单次list最大允许值
     */
    @ConfElement(name = "query_deduct_bill_by_repay_apply_no_limit_size")
    private Integer queryDeductBillByRepayApplyNoLimitSize = 10;

    /**
     * 查询扣款单，线程等待时间
     */
    @ConfElement(name = "query_deduct_bill_wait_milliseconds")
    private Long lqueryDeductBillWaitMilliSeconds = 3000L;

    /**
     * 线程池相关配置
     */
    @ConfElement(name = "thread_pool_config")
    private ThreadPoolConfig threadPoolConfig;

    /**
     * 查询读从库开关 true 打开
     */
    @ConfElement(name = "repayengine_query_from_slave_switch")
    private Boolean queryFromSlaveSwitch = Boolean.FALSE;

    /**
     * 还款提交订单数最大允许值
     */
    @ConfElement(name = "repay_submit_order_num_limit_size")
    private Integer repaySubmitOrderNumLimitSize = 10;

    /**
     * 优惠券返现配置信息
     */
    @ConfElement(name = "repayengine_rebate_bill_config")
    private RebateBillConfig rebateBillConfig = new RebateBillConfig();

    /**
     * 线下还款使用挡板直接成功开关配置，后期验证后可删除
     */
    @ConfElement(name = "ao_offline_repay_success_conf")
    private Boolean aoOfflineRepaySuccessConf = Boolean.FALSE;


    /**
     * 资金工作日配置
     */
    @ConfElement(name = "fundcore_work_day_conf")
    private Map<String, List<String>> fundcoreWorkDayConf = new HashMap<>();

    /**
     * 扣款单类型配置
     */
    @ConfElement(name = "deduct_bill_type_conf")
    private Map<String, List<ComponentInfoEnum>> deductBillTypeConf = new HashMap<>();

    /**
     * 资方已结清资金包配置，兼容查询不到资方订单信息时配置。
     * 只配置bank时，表示该bank下所有资金包
     * 否则按照BANK-ASSET格式配置。
     */
    @ConfElement(name = "repayengine_fund_pay_off_bank_asset_list")
    private List<String> fundPayOffBankAssetList = Lists.newArrayList();

    /**
     * MQ 迁移事件灰度uid
     */
    @ConfElement(name = "repayengine_mq_gray_event_uid_list")
    private List<String> mqGrayEventUidList = Lists.newArrayList();


    /**
     * MQ迁移事件灰度日志开关
     */
    @ConfElement(name = "repayengine_mq_gray_event_print_log_conf")
    private Boolean mqGrayEventPrintLogConf = Boolean.TRUE;

    /**
     * paymentcore下线灰度配置
     */
    @ConfElement(name = "repayengine_paymentcore_offline_gray_conf")
    private Map<String, List<String>> paymentcoreOfflineGaryConf = new HashMap<>();

    /**
     * bizflow流程key，新版本1.5不支持自定义。测试、生产会不同
     */
    @ConfElement(name = "repayengine_bizflow_bizKey_conf")
    private Map<String, String> bizFlowBizKeyConf = new HashMap<>();




    /**
     * 大表治理,归档数据job。存留上次job执行查询条件（startDate）时间。单位：天，默认10天
     */
    @ConfElement(name = "repayengine_arch_job_redis_days_out")
    private Long repayDataArchRedisDaysOut = 10L;

    /**
     * 大表治理查询灰度开关配置。
     */
    @ConfElement(name = "repayengine_hbase_query_config")
    private HBaseQueryConfig hBaseQueryConfig = new HBaseQueryConfig();

    /**
     * REQ-34526 RE大表治理：冷热数据查询配置（ArchiveQueryService）。
     */
    @ConfElement(name = "repayengine_archive_query_config")
    private ArchiveQueryConfig archiveQueryConfig = new ArchiveQueryConfig();

    /**
     * 使用还款卡作为返现卡 灰度配置 by 还款方式
     */
    @ConfElement(name = "repayengine_use_repay_card_refund_gray_conf")
    private Map<String, List<String>> useRepayCardRefundGaryConf = new HashMap<>();


    /**
     * 重资产分期制新还款流程灰度uid
     */
    @ConfElement(name = "${spring.application.name}_new_heavy_repay_gary_uid_conf")
    private List<String> newHeavyRepayGrayUidConf = Lists.newArrayList();

    /**
     * 并行执行preRepay、还款试算线程等待时间
     */
    @ConfElement(name = "heavy_repay_syn_wait_milli_seconds")
    private Long heavyRepaySynWaitMilliSeconds = 2000L;

    /**
     * DCP 提前还当期灰度配置。
     */
    @ConfElement(name = "dcp_early_repay_curr_plan_gary_uid_conf")
    private List<String> dcpEarlyRepayCurrPlanGrayUidConf = Lists.newArrayList();

    /**
     * 系统标识
     */
    @ConfElement(name = "${spring.application.name}_system_flag_info")
    private String systemFlag = "flagREA";


    /**
     * preRepay 校验灰度配置
     * key：repayWay
     * value：
     *        key：bank
     *        value：uid
     */
    @ConfElement(name = "repayengine_pre_repay_check_gray_conf")
    private Map<String, Map<String, List<String>>> preRepayCheckConf = new HashMap<>();

    /**
     * 扣款渠道策略输出金额类型其对应配置项
     */
    @ConfElement(name = "repayengine_deduct_amt_type_conf")
    private Map<String, DeductAmtTypeConfigVo> deductAmtTypeConfig = new HashMap<>();

    /**
     * 走新流程灰度配置
     * key为 STAGE、BILL
     */
    @ConfElement(name = "${spring.application.name}_gray_new_bizflow_uid_conf")
    private Map<String, List<String>> grayNewBizflowUidConfig = new HashMap<>();

    /**
     * 扣款渠道策略输出资方应收，但是需要扣客账本息的资金包列表
     */
    @ConfElement(name = "repayengine_fund_deduct_principal_fee_asset_list")
    private List<String> fundDeductPrincipalFeeAssetList = Lists.newArrayList();

    /**
     * 提前结清场景触发兜底扣款，需合并扣款的资金包列表
     * 当有且仅有SELF时不处理。
     */
    @ConfElement(name = "repayengine_bottom_merge_deduct__asset_list")
    private List<String> mergeBottomDeductAssetList = Lists.newArrayList();

    /**
     * 提前结清返现成功后发现MQ消息开关
     * Y  打开
     * N  关闭
     */
    @ConfElement(name = "repayengine_refund_success_send_message_conf")
    private String refundSendMsgConf = "N";

    /**
     * 扣款失败通过策略转换话术灰度uid
     */
    @ConfElement(name = "deduct_fail_refresh_msg_gary_uid_conf")
    private List<String> deductFailMsgGrayUid = Lists.newArrayList();


    /**
     * 通知资金incomeNotifyList接口流水号变更灰度uid
     */
    @ConfElement(name = "income_notify_list_biz_serial_gray_uid_conf")
    private List<String> notifyListBizSerialGrayUid = Lists.newArrayList();

    /**
     * 迁移payment的usePayV2和searchlogV2接口灰度uid配置
     */
    @ConfElement(name = "payment_deduct_gray_v2_uid_conf")
    private List<String> paymentDeductGrayV2Uid = Lists.newArrayList();

    /**
     * 资方动码后置资方列表
     * 用于轻资产同步还款 Vl3.2.0 灰度路由，按资方和uid前缀匹配
     */
    @ConfElement(name = "fundcore_postposition_asset_conf")
    private List<PostpositionAssetBo> postpositionAssetBoList = Lists.newArrayList();

    /**
     * 出让订单还款配置
     */
    @ConfElement(name = "hbloandeal_sold_order_repay_config")
    private SoldOrderRepayConfBo soldOrderRepayConfig = new SoldOrderRepayConfBo();

    /**
     * 产品组配置
     */
    @ConfElement(name = "cn.sunline.cls.param.def.ProductGroup")
    private Map<String, ProductGroup> productGroups = Maps.newHashMap();

    /**
     * 退款跳过还款单校验的场景列表
     * 配置的refundScene值命中时，跳过t_repayment_bill还款单状态检查
     */
    @ConfElement(name = "repayengine_refund_skip_repayment_check_scenes")
    private List<RefundScene> refundSkipRepaymentCheckScenes = Lists.newArrayList(RefundScene.INVOICE_QUERY);
}
