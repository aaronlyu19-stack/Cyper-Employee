package cn.caijiajia.lendengine.common.util;

import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

public class LEGraySwitchUtil {

    public static String convertLendSource(String lendSource, String uid, FunSwitchSmartGrayConfig funSwitchSmartGrayConfig) {
        return lendSource;
    }
    /**
     * 是否打开指定开关，根据指定 key 灰度
     */
    public static boolean isSwitchOn(IFunSwitch funSwitch, String key, FunSwitchSmartGrayConfig funSwitchSmartGrayConfig) {
        return FunSwitchSmartGrayConfig.isSwitchOn(funSwitch, funSwitchSmartGrayConfig, key);
    }

}
