package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * desc: 账务事件
 *
 * @author 1+7
 * @date 2024/8/18 11:28 AM
 */
@Getter
@AllArgsConstructor
public enum LoanEventEnum {
    /* ------------------- 客户账账事件定义begin ------------------- */

    /**
     * 放款入账
     */
    CREATION("放款入账", "ORDER_LEND_REVERSE"),

    /**
     * 放款入账冲销
     */
    ORDER_LEND_REVERSE("放款入账冲销", "CREATION"),

    /**
     * 还款入账 /应分润
     */
    REPAY("还款入账", "REPAY_REVERSE"),

    /**
     * 还款入账冲销
     */
    REPAY_REVERSE("还款入账冲销", "REPAY"),

    /**
     * 调账
     */
    ADJUST("调账", "ADJUST"),

    /**
     * 退货
     */
    REFUND("退货", null),

    /**
     * 资产打标
     */
    TAG("资产打标", null),

    /**
     * 计提
     */
    ACCTING("计提", null),

    /**
     * 出账
     */
    OUT_ACCOUNT("出账", "OUT_ACCOUNT_REVERSE"),

    /**
     * 出账冲销
     */
    OUT_ACCOUNT_REVERSE("出账冲销", "OUT_ACCOUNT_REVERSE"),
    /**
     * 逾期结转
     */
    SHIFT_EXCEED_STATUS("逾期结转", "SHIFT_EXCEED_STATUS"),

    /**
     * 出息出费
     */
    INTEREST_AND_LATE_FEE("出息出费", "ADJUST"),

    /**
     * 代偿
     */
    REPAY_COMPENSATE("代偿入账", "COMPENSATORY_REVERSE"),
    /**
     * 回购 资账应回购
     */
    BUYBACK("回购入账", "BUYBACK_REVERSE"),

    /**
     * 修复TC默认事件
     */
    MANUAL_FIX("修复TC默认事件", null),

    /**
     * 扣款
     */
    DEDUCT("扣款", "DEDUCT_REVERSE"),

    /**
     * 扣款冲销
     */
    DEDUCT_REVERSE("扣款冲销", "DEDUCT"),

    /**
     * 结清应退款
     */
    REFUND_AMOUNT("结清应退款", null),

    /**
     * 结清实际退款
     */
    REFUNDED_AMOUNT("结清实际退款", null),

    /* ------------------- 客户账账事件定义end ------------------- */

    /* ------------------- 资金账事件定义begin ------------------- */
    LEND("放款入账", "LEND_REVERSE"),
    LEND_REVERSE("放款入账冲销", "LEND"),
    DUE_ADJUST("调整", "DUE_ADJUST"),
    SETTLEMENT("实结算", "SETTLEMENT_REVERSE"),
    /**
     * REPAY_REVERSE("应结冲销-应分润冲销"),
     **/
    COMPENSATORY_REVERSE("应结冲销-应代偿冲销", null),
    BUYBACK_REVERSE("应结冲销-应回购冲销", null),

    SETTLEMENT_REVERSE("实结冲销", "SETTLEMENT"),
    COMPENSATION_SETTLEMENT("代偿结算", "COMPENSATION_SETTLEMENT_REVERSE"),
    BUYBACK_SETTLEMENT("回购结算", "BUYBACK_SETTLEMENT_REVERSE"),
    COMPENSATION_SETTLEMENT_REVERSE("代偿结算", "COMPENSATION_SETTLEMENT"),
    BUYBACK_SETTLEMENT_REVERSE("回购结算", "BUYBACK_SETTLEMENT");

    /* ------------------- 资金账事件定义end ------------------- */;

    private final String desc;

    private final String reverseEvent;

    /**
     * 获取枚举
     *
     * @param indicator indicator
     * @return LoanEventEnum
     */
    public static LoanEventEnum valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return LoanEventEnum.valueOf(indicator);
    }

    /**
     * 实结事件
     * @return List<LoanEventEnum>
     */
    public static List<LoanEventEnum> settlementEvent(){
        return Lists.newArrayList(SETTLEMENT, COMPENSATION_SETTLEMENT, BUYBACK_SETTLEMENT);
    }

    /**
     * 实结事件
     * @return List<LoanEventEnum>
     */
    public static List<LoanEventEnum> schdSettlementEvent(){
        return Lists.newArrayList(REPAY, REPAY_COMPENSATE, BUYBACK);
    }
}
