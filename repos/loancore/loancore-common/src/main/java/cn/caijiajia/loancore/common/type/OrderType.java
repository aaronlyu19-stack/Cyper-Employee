package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付订单类型
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum OrderType {
    /**
     * 提款
     */
    WITHDRAW(false),
    /**
     * 退货
     */
    RETURN(false),
    /**
     * 约定批扣
     */
    DD_REPAY(true),
    /**
     * 提前结清
     */
    ADV_SETTLE(true),
    /**
     * 展期
     */
    EXTEND(false),
    /**
     * 主动还款
     */
    MANUAL_REPAY(true),
    /**
     * 代偿还款
     */
    COMPENSATION_REPAY(true),
    /**
     * 回购还款
     */
    BUYBACK_REPAY(true),
    /**
     * 缴款补入账
     */
    OFFLINE_REPAY(true),
    /**
     * 还款撤销
     */
    REPAY_REVOKE(false),
    /**
     * 账务锁单
     */
    ACCOUNTING_LOCK(false),
    /**
     * 还款应结入账
     */
    REPAY_SCHD_ACTUAL(false);

    /**
     * 是否还款
     */
    private final boolean isRepay;


    public DeductType deductType() {
        return DeductType.valueOf(this.name());
    }

}
