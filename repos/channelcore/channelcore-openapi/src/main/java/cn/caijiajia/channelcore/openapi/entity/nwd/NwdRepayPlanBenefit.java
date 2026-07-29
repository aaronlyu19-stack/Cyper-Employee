package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 还款计划权益对象
 */
@Getter
@Setter
@NoArgsConstructor
public class NwdRepayPlanBenefit {

    /**
     * 还款期次，如：1,2, ...
     */
    private Integer index;

    /**
     * 本期应还总金额，单位：分
     */
    private Integer totalAmount;

    /**
     * 本期应还本金，单位：分
     */
    private Integer principalAmount;

    /**
     * 本期应还利息，单位：分
     */
    private Integer interestAmount;

    /**
     * 本期应还费用（本息外的所有费用和），单位：分
     */
    private Integer feeAmount;


}