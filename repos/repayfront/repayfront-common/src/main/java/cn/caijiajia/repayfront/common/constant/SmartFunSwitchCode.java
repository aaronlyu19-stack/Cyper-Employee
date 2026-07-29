package cn.caijiajia.repayfront.common.constant;

import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用于简单开关枚举-灰度开关升级版
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/14
 */
@Getter
@AllArgsConstructor
public enum SmartFunSwitchCode {
    /**
     * 通过即时标签获取回购标记（用于线上还款检查）
     */
    GET_CLAIM_BY_CLC_ONLINE(SmartCommonSwitch.of("getClaimByClcOnline")),
    /**
     * 通过即时标签获取回购标记（用于线下还款检查）
     */
    GET_CLAIM_BY_CLC_OFFLINE(SmartCommonSwitch.of("getClaimByClcOffline")),

    /**
     * 黑暗期配置是否看资金配置
     */
    REPAY_DARK_PERIOD(SmartCommonSwitch.of("repayDarkPeriod")),

    /**
     * 还款检查对黑暗期话术，打开时使用新话术，关闭时使用原话术
     */
    REPAY_CHECK_DARK_MSG(SmartCommonSwitch.of("repayCheckDarkMsg")),

    /**
     * 支持还享花订单按订单执行还款校验
     */
    SUPPORT_DCP_ORDER_REPAY_CHECK(SmartCommonSwitch.of("supportDcpOrderRepayCheck")),
    ;

    private IFunSwitch funSwitch;

}
