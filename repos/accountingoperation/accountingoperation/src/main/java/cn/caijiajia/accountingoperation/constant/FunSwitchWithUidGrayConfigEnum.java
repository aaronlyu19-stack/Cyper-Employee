package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

public enum FunSwitchWithUidGrayConfigEnum implements IFunSwitch {
    OFFLINE_REPAY_CALL_RE_GRAY_SWITCH("OFFLINE_REPAY_CALL_RE_GRAY_SWITCH",true),
    MANUAL_DEDUCT_EVENT_SEND_SWITCH("MANUAL_DEDUCT_EVENT_SEND_SWITCH", true),
    OFFLINE_EVENT_SEND_SWITCH("OFFLINE_EVENT_SEND_SWITCH",true)
    ;

    private String funName;

    private Boolean signal;

    FunSwitchWithUidGrayConfigEnum(String funName, boolean signal) {
        this.funName = funName;
        this.signal = signal;
    }

    @Override
    public String getFunName() {
        return this.funName;
    }

    @Override
    public Boolean getSignal() {
        return this.signal;
    }

}
