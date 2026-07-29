package cn.caijiajia.repayengine.common.constant;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用于简单开关枚举-灰度开关升级版
 *
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/14
 */
@Getter
@AllArgsConstructor
public enum SmartFunSwitchCode {
    /**
     * 产品工厂未判断出是否账单制埋点开关
     */
    PRODUCT_FACTORY_IS_BILL_FAILED(SmartCommonSwitch.of("productFactoryIsBillFailed")),

    /**
     * 重资产优惠券返现，灰度规则：uid
     */
    REBATE_BILL_HEAVY_SWITCH(SmartCommonSwitch.of("rebateBillHeavySwitch")),
    /**
     * 账期制优惠券返现，灰度规则：uid
     */
    REBATE_BILL_BILL_SWITCH(SmartCommonSwitch.of("rebateBillSwitch")),
    ;

    private IFunSwitch funSwitch;

}
