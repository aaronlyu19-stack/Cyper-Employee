package cn.caijiajia.payment.common.configuration.entity.switchkey.function;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 对接trade-common，灰度开关升级版，基于任何传入的字符串做灰度
 */
@Slf4j
@Component
public class PaymentConfigSmartFunctions {

    @Autowired
    private PaymentConfigs paymentConfigs;
    /**
     * 是否打开指定开关，包含uid灰度
     * 若 grayInput 为空，则返回false
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch, String grayInput) {
        return FunSwitchSmartGrayConfig.isSwitchOn(funSwitch.getSwitch(), paymentConfigs.getFunSmartGraySwitch(), grayInput);
    }

    /**
     * 是否打开指定开关
     */
    public boolean isSwitchOn(FunSwitchCode funSwitch) {
        return isSwitchOn(funSwitch, null);
    }

}
