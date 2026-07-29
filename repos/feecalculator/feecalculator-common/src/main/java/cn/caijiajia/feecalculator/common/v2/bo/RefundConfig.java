package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.constant.LoanCalcType;
import lombok.*;

import java.math.BigDecimal;

/**
 * @author zhangxin
 * @date 2020-05-10 10:56
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundConfig {

    /**
     * 是否退款
     */
    private Boolean refundFlag;

    /**
     * 退款规则
     */
    private String refundRule;

    /**
     * 退款挡板
     */
    private BigDecimal fundFeeRateLimit;

    /**
     * 退款下限
     */
    private Integer minRefundLimit;

    /**
     * 挡板类型
     */
    private LoanCalcType loanCalcType;
}
