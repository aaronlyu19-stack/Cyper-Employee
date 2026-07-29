package cn.caijiajia.fundcore.util;

import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

/**
 * 功能恢复公共类
 */
public class FunctionGraySwitchUtil {

    /**
     * 是否打开指定开关，根据指定 key 灰度
     */
    public static boolean isSwitchOn(IFunSwitch funSwitch, String key, FunSwitchSmartGrayConfig funSwitchSmartGrayConfig) {
        return FunSwitchSmartGrayConfig.isSwitchOn(funSwitch, funSwitchSmartGrayConfig, key);
    }

}
