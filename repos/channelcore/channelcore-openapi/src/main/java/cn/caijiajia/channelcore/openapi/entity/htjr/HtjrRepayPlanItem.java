package cn.caijiajia.channelcore.openapi.entity.htjr;

import lombok.*;

import java.io.Serializable;

/**
 * 还款计划明细
 *
 * @author wuxiaoxing
 * @date 2024/7/5 17:56
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepayPlanItem implements Serializable {
    private static final long serialVersionUID = 7077603197703567664L;
    /**
     * 期次
     */
    private Integer termNo;
    /**
     * 本期应还总额	 单位：分
     */
    private Integer termAmount;
    /**
     * 本期应还本金
     */
    private Integer termPrincipal;
    /**
     * 本期应还利息
     */
    private Integer termInterest;
    /**
     * 本期应还本金罚息
     */
    private Integer termPrinPenalty;
    /**
     * 本期应还利息罚息
     */
    private Integer termInterPenalty;
    /**
     * 本期应还服务费
     */
    private Integer termFee;
    /**
     * 本期应还保险费用
     */
    private Integer termInsuranceAmount;
    /**
     * 本期应还担保费用
     */
    private Integer termGuaranteeAmount;
    /**
     * 本期应还担保咨询费用
     */
    private Integer termGuaranteeConsultAmount;
    /**
     * 本期优惠金额
     */
    private Integer termReductionAmount;
    /**
     * 应还款日期
     * 格式：yyyyMMdd
     */
    private String shouldRepayDate;
    /**
     * 逾期天数
     */
    private Integer overdueDays;


}
