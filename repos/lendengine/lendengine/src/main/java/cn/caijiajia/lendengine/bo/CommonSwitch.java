package cn.caijiajia.lendengine.bo;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

/**
 * @author zengxiaojie
 * @date 2020-02-11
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
