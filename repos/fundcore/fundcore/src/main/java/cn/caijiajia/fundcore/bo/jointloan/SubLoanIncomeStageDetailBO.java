package cn.caijiajia.fundcore.bo.jointloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 子借据入账分期明细
 *
 * @author huchen
 * @date 2025/07/30
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SubLoanIncomeStageDetailBO {

    /**
     * 子借据分期本次实还金额
     */
    private Integer repayAmount;
    /**
     * 子借据分期本次实还本金
     */
    private Integer repayPrincipal;
    /**
     * 子借据分期本次实还利息
     */
    private Integer repayInterest;
    /**
     * 子借据分期本次实还保费
     */
    private Integer repayGuaranteeFee;
    /**
     * 子借据分期本次实还罚息
     */
    private Integer repayPen;
    /**
     * 子借据分期计划号
     */
    private String stagePlanNo;
    /**
     * 子借据分期号
     */
    private Integer stageNo;
}
