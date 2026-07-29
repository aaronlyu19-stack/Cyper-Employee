package cn.caijiajia.repayengine.common.constant;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

/**
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/14
 */
public class SmartCommonSwitch implements IFunSwitch {

    private final String funName;
    private final boolean signal;

    private SmartCommonSwitch(String funName, boolean signal) {
        this.funName = funName;
        this.signal = signal;
    }

    public static SmartCommonSwitch of(String funName, boolean signal) {
        return new SmartCommonSwitch(funName, signal);
    }

    public static SmartCommonSwitch of(String funName) {
        return of(funName, false);
    }


    @Override
    public String getFunName() {
        return funName;
    }

    @Override
    public Boolean getSignal() {
        return signal;
    }
}
