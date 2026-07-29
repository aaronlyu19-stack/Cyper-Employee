package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

/**
 * @author liMingLiang
 * @date 2019-04-17
 */
public class CommonSwitch implements IFunSwitch {

    private final String funName;
    private final boolean signal;

    private CommonSwitch(String funName, boolean signal) {
        this.funName = funName;
        this.signal = signal;
    }

    public static CommonSwitch of(String funName, boolean signal) {
        return new CommonSwitch(funName, signal);
    }

    public static CommonSwitch of(String funName) {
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
