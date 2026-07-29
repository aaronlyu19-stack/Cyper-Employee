package cn.caijiajia.repayengine.service.impl.function;

import cn.caijiajia.repayengine.common.constant.SmartFunSwitchCode;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 对接trade-common，灰度开关升级版，基于任何传入的字符串做灰度
 */
@Component
public class ConfigSmartFunctions {

    @Autowired
    private Configs configs;
    /**
     * 是否打开指定开关，包含uid灰度
     * 若 grayInput 为空，则返回false
     */
    public boolean isSwitchOn(SmartFunSwitchCode funSwitch, String grayInput) {
        return FunSwitchSmartGrayConfig.isSwitchOn(funSwitch.getFunSwitch(), configs.getFunSmartGraySwitch(), grayInput);
    }

    /**
     * 是否打开指定开关
     */
    public boolean isSwitchOn(SmartFunSwitchCode funSwitch) {
        return isSwitchOn(funSwitch, null);
    }

}
