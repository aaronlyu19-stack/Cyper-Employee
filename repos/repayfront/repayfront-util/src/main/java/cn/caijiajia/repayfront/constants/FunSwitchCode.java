package cn.caijiajia.repayfront.constants;

import cn.caijiajia.repayfront.configuration.dto.CommonSwitch;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.Getter;

/**
 * 用于简单开关枚举
 *
 * @author liMingLiang
 * @date 2019-04-16
 */
public enum FunSwitchCode {

    /**
     * funSwitchCode
     */
    REPAY_DARK_PERIOD(CommonSwitch.of("repayDarkPeriod")),
    ;

    @Getter
    private final IFunSwitch funSwitch;

    FunSwitchCode(IFunSwitch funSwitch) {
        this.funSwitch = funSwitch;
    }
}
