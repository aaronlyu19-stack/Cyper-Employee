package cn.caijiajia.fundcore.bo.jointloan;

import lombok.*;

import java.math.BigDecimal;

/**
 * 联合贷子借据还款试算结果
 *
 * @author 黄士民
 * @date 2025/6/1 00:16
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubLoanRepayTrialBo {

    /**
     * 联合贷子资方
     */
    private String subFund;

    /**
     * 联合贷子资金包
     */
    private String subAssetId;

    /**
     * 联合贷子借据号
     */
    private String subLoanReceiptNo;

    /**
     * 利息
     */
    private BigDecimal interest;

    /**
     * 本金
     */
    private BigDecimal principal;

    /**
     * 试算金额
     */
    private BigDecimal trialAmount;

    /**
     * 结清额外手续费
     */
    private BigDecimal earlySettleFee;

    /**
     * 提前还款手续费
     */
    private BigDecimal advanceRepayFee;

    /**
     * 应还总金额
     */
    private BigDecimal totalAmt;

    /**
     * 复利
     */
    private BigDecimal compoundInterest;

    /**
     * 罚息
     */
    private BigDecimal penaltyInterest;
}
