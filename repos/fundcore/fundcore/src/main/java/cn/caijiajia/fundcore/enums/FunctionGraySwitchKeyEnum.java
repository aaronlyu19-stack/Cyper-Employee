package cn.caijiajia.fundcore.enums;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.Getter;

public enum FunctionGraySwitchKeyEnum implements IFunSwitch {
    // 比利宝getStageOrder不通过网关读取，读取本地stagePlan
    GET_STAGE_ORDER_READ_FROM_LOCAL("getStageOrderReadFromLocal", false),
    LOAN_CORE_REPAY_PLAN("loanCoreRepayPlan", false),
    LIGHT_ASSET_ACCOUNT_INFO_DOWN_STRATEGY("lightAssetAccountInfoDownStrategy", false),
    LIGHT_ASSET_GET_STAGE_ORDER_DOWN_STRATEGY("lightAssetGetStageOrderDownStrategy", false),
    LIGHT_ASSET_CREDIT_ACCESS_DOWN_STRATEGY("lightAssetCreditAccessDownStrategy", false),
    GET_STAGE_ORDER_OFFLINE_FUND("getStageOrderOfflineFund", false),
    GET_BIZ_FLOW_BY_NEW_FUNCTION("getBizFlowByNewFunction", false),
    GET_REPAY_CARD_BY_CARDENGINE_SWITCH("getRepayCardByCardEngineSwitch", false),
    FUND_DARK_FROM_FUND_CONFIG_SWITCH("fundDarkFromFundConfigSwitch", false),
    UNLIMITED_DARK_PERIOD_CONFIG_SWITCH("unLimitedDarkPeriodConfigSwitch", false),
    NOT_REQUIRED_CREDIT_ACCESS("notRequiredCreditAccess",false),
    LIGHT_ASSET_SYNC_FUND_CREDIT_LIMIT("lightAssetSyncFundCreditLimit",false),

    ;

    @Getter
    private final String funName;

    @Getter
    private final Boolean signal;

    FunctionGraySwitchKeyEnum(String funName, Boolean signal) {
        this.funName = funName;
        this.signal = signal;
    }
}
