package cn.caijiajia.lendengine.constant;

import cn.caijiajia.lendengine.bo.CommonSwitch;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

/**
 * 用于简单开关枚举
 *
 * @author zengxiaojie
 * @date 2020-02-11
 */
public enum FunSwitchCode {

    NEW_ACCOUNT_SWITCH(CommonSwitch.of("newAccountSwitch")),
    NEW_EVENT_HANDLER_SWITCH(CommonSwitch.of("newEventHandlerSwitch")),
    IS_USE_POLL_V2(CommonSwitch.of("isUsePollV2")),
    NEW_ORDER_NO_SWITCH(CommonSwitch.of("newOrderNoSwitch")),
    PRINT_LOG_SWITCH(CommonSwitch.of("printLogSwitch")),
    CALL_LOAN_QUERY_ORDER_COUNT_SWITCH(CommonSwitch.of("callLoanQueryOrdersSwitch")),
    ENJOYPAY_LOANCORE_SWITCH(CommonSwitch.of("enjoyPayLoanCoreSwitch")),
    //    RAISECREDIT_TO_RISKACCOUNTENGINE_SWITCH(CommonSwitch.of("raiseLimitChangeSwitch")),
    LEND_NOTIFY_LIMIT_SWITCH(CommonSwitch.of("lendNotifyLimitSwitch")),
    LENDENGINE_LEND_DARK_PERIOD_SWITCH(CommonSwitch.of("lendEngineLendDarkSwitch")),
    LOAN_LEND_DATE_SWITCH(CommonSwitch.of("loanLendDateSwitch")),
    RECEIVE_DOCKING_LEND_MSG_SWITCH(CommonSwitch.of("receiveDockingLendMsgSwitch")),
    RECEIVE_DOCKING_LEND_MSG_UID_SWITCH(CommonSwitch.of("receiveDockingLendMsgUidSwitch")),
    RISK_AUDIT_TE_FLAG_UID_SWITCH(CommonSwitch.of("riskAuditTeFlagUidSwitch")),
    LIGHT_FUND_QUERY_DOCKING_PLAN_SWITCH(CommonSwitch.of("lightFundQueryDockingPlanSwitch"));

    private IFunSwitch funSwitch;

    FunSwitchCode(IFunSwitch funSwitch) {
        this.funSwitch = funSwitch;
    }

    public IFunSwitch getSwitch() {
        return funSwitch;
    }
}
