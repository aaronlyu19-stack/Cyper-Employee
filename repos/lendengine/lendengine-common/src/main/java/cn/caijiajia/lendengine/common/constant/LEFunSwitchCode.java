package cn.caijiajia.lendengine.common.constant;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.Getter;

public enum LEFunSwitchCode implements IFunSwitch {

    /**
     * LEFunSwitchCode
     */
    APR_NEW_PRODUCT_SWITCH("aprNewProductSwitch", false),
    //lendV3
    LEND_V3_BANK_LIST_CACHE_SWITCH("lendV3BankListCacheSwitch", false),

    /**
     * todolml 待移除
     */
    REALRISK_BLOCK_CODE("realriskBlockCode", false),
    // todo 未开量的灰度移除
    FUND_REPAY_TYPE_BUILD("fundRepayTypeBuild", false),

    /**
     * 利率刷新
     */
    REFRESH_PRICING_AND_FEE_RATE("refreshPricingAndFeeRate", false),

    DO_STRATEGY_RESULT("doStrategyResult", false),

    /**
     * 头寸通过缓存获取开关
     */
    TC_GET_BY_CACHE_SWITCH("tcGetByCacheSwitch", false),

    /**
     * 断直连风控审核空跑灰度
     */
    CUT_LINE_AUDIT_DRYRUN_SWITCH("cutLineAuditDryrunSwitch", false),

    /**
     * hold账金额下线灰度
     */
    HOLD_LEND_AMOUNT_DEAD_LINE_SWITCH("holdLendAmountDeadLineSwitch", false),

    /**
     * 轻资产额度查询灰度（灰度内查询额度系统）
     */
    LIGHT_LIMIT_QUERY_BY_ACCOUNT("lightLimitQueryByAccount", false),

    /**
     * bizFlow升级灰度
     */
    BIZ_FLOW_TO_15("bizFlowTo15", false),

    /**
     * bizFlow升级灰度
     */
    BIZ_FLOW_TO_15_STATELESS("bizFlowTo15Stateless", false),

    /**
     * 断直连风控审核熔断灰度
     */
    CUTLINE_LEND_AUDIT_OVERTIME("cutlineLendAuditOvertime", false),

    /**
     * 重转轻策略迁移灰度
     */
    HEAVY_TO_LIGHT_STRATEGY_TRANSFER_GRAY("heavyToLightStrategyTransferGray", false),

    /**
     * 轻资产轮询灰度
     */
    LIGHT_RE_ROUTE_LENT_GRAY("lightReRouteLentGray", false),

    /**
     * 实名校验灰度
     */
    REAL_NAME_VERIFY_GRAY("realNameVerifyGray", false),

    /**
     * 入账兜底获取查询订单放款状态
     */
    QUERY_BANK_STAGE_ORDER("queryBankStageOrder", false),

    /**
     * 断直连模式查询切换
     */
    CUT_LINE_MODEL_QUERY_SWITCH("cutLineModelQuery", false),

    /**
     * le预借款调用collector（获取申完时间&获取lawid）改Ac
     */
    COLLECTOR_AC_SWITCH_GRAY("collectorAcSwitch", false),

    /**
     * 用户状态校验
     */
    USER_STATUS_VERIFY_GRAY("userStatusVerify", false),

    SELECT_FAIL_BANK_FROM_DATABASE("selectBankFromDataSwitch", false),

    RAISE_CREDIT_DOWN("raiseCreditDown", false),

    /**
     * 放款增信灰度配置
     */
    LEND_SUBMIT_CREDIT_GRAY_CONFIG("lendSubmitCreditGray", false),

    /**
     * 放款增信同步调用灰度
     */
    LEND_SUBMIT_CREDIT_SYNC_GRAY_CONFIG("lendSubmitCreditSyncGray", false),

    HEAVY_TRIAL_V2_SWITCH("heavyTrialV2Switch", false),
    /**
     * 异步路由灰度开关(同时控制缓存锁)
     */
    LEND_ROUTE_ASYNC_SWITCH("lendRouteAsync", false),


    /**
     * 试算服务重构灰度开关
     * 控制是否使用新的试算服务架构(RequestBuilder + ResponseConverter)
     */
    LOAN_TRIAL_REFACTOR_GRAY("loanTrialRefactorGray", false),

    /**
     * 新户过滤配置
     */
    NEW_APPLY_USER_FILTER_GRAY("newApplyUserFilterGray", false),

    /**
     * 额度系统额度TCC接口切换
     */
    RISK_ACCOUNT_ENGINE_LIMIT_TCC_MIGRATE("limitTccMigrate", false),

    /**
     * 权益资金包分期费率校验灰度：灰度内权益资金包使用 customerRateCap 替代 maxInterestRate
     */
    EQUITY_FUND_STAGE_FEE_RATE_GRAY("equityFundStageFeeRateGray", false),

    /**
     * REQ-34839 息费明细改造：放款轮询「支持路由的资金列表（大列表）」白名单过滤灰度。
     * 未命中灰度则不执行白名单过滤，轮询行为同现状（降级）。
     */
    ROUTABLE_FUND_WHITELIST_GRAY("routableFundWhitelistGray", false),
    ;

    @Getter
    private final String funName;

    @Getter
    private final Boolean signal;


    LEFunSwitchCode(String funName, Boolean signal) {
        this.funName = funName;
        this.signal = signal;
    }


}
