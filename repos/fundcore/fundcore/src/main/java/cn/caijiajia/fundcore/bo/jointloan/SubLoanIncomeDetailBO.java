package cn.caijiajia.fundcore.bo.jointloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 子借据入账明细
 *
 * @author huchen
 * @date 2025/07/29
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SubLoanIncomeDetailBO {

    /**
     * 子assetId
     */
    private String subAssetId;
    /**
     * 子借据号
     */
    private String subLoanNo;
    /**
     * 子借据本次实还金额
     */
    private Integer subRepayAmount;
    /**
     * 子借据本次实还本金
     */
    private Integer subRepayPrincipal;
    /**
     * 子借据本次实还利息
     */
    private Integer subRepayInterest;
    /**
     * 子借据本次实还保费
     */
    private Integer subRepayGuaranteeFee;
    /**
     * 子借据本次实还罚息
     */
    private Integer subRepayPen;
    /**
     * 是否联合行
     */
    private boolean jointFund;
    /**
     * 子借据分期计划明细
     */
    private List<SubLoanIncomeStageDetailBO> subRepayIncomeStageDetails;
}
