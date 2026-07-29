package cn.sunline.cls.param.enums;

import java.util.Arrays;

/**
 * <pre>
 * 退款类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/1
 */
public enum RefundType {

    /**
     * 超挡板退款应退记账
     */
    APPLY(false),
    /**
     * 补偿退款-超挡板退款-退票重汇
     */
    MANUAL_RECOUP_REFUND(false),
    /**
     * 超挡板退款-实退款
     */
    REFUNDED(false),
    /**
     * 补偿退款
     */
    REFUNDED_COMPENSATE(false),
    /**
     * 返现退款发起
     */
    APPLY_REBATE(true),
    /**
     * 返现实退
     */
    REFUNDED_REBATE(true),
    /**
     * 补偿退款-返现退款-退票重汇
     */
    MANUAL_RECOUP_REFUND_REBATE(true),

    ;

    private boolean rebate;

    public boolean isRebate() {
        return rebate;
    }

    RefundType(boolean rebate) {
        this.rebate = rebate;
    }

    /**
     * 判断是否返现退款
     *
     * @param refundType
     * @return
     */
    public static boolean isRebateRefund(String refundType) {
        return Arrays.stream(RefundType.values())
                .filter(it -> it.name().equals(refundType))
                .map(RefundType::isRebate)
                .findFirst()
                .orElse(false);
    }

    /**
     * 映射退款类型
     *
     * @param refundType
     * @return RefundType
     */
    public static RefundType valueFrom(String refundType) {
        return Arrays.stream(RefundType.values())
                .filter(it -> it.name().equals(refundType))
                .findFirst()
                .orElse(null);
    }
}
