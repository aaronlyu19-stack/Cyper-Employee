package cn.caijiajia.paymentengine.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum ThirdPartyEnum {
    /**
     * 工单还款
     */
    WORK_ORDER,
    OVER_PAYMENT,
    //溢缴款还款
    BALANCE_PAY,
    /**
     * 线下还款
     */
    OFFLINE_REPAY,

    SHUHE("数禾"),
    XIAODAI("小贷"),
    ZHONGHEXIN("中禾信"),
    ZHX("中禾信"),
    CMB("数禾"),
    ;

    private String desc;

}
