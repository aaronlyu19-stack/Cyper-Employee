package cn.caijiajia.fundcore.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 还款计划成分类型枚举
 *
 * @author huanghonggui
 * @date 2024/10/22
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public enum StagePlanComponentType {

    /**
     * 本金
     */
    PRINCIPAL("本金"),
    /**
     * 手续费
     */
    FEE("手续费"),
    /**
     * 担保费
     */
    WARRANTY_FEE("担保费"),
    /**
     * 滞纳金
     */
    LATE_FEE("滞纳金"),
    /**
     * 罚息
     */
    INTEREST("罚息"),
    /**
     * 服务费
     */
    MERCHANT_FEE("服务费"),
    /**
     * 提前结清手续费
     */
    EARLY_SETTLE_FEE("提前结清手续费"),
    /**
     * 总额
     */
    AMOUNT("总额"),
    /**
     * 复利
     */
    COMPOUND_INTEREST("复利"),

    /**
     * 罚息+滞纳金
     */
    NEW_LATE_FEE("罚息+滞纳金");

    private String desc;
}
