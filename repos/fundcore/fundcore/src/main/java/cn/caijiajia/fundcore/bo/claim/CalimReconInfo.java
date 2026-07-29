package cn.caijiajia.fundcore.bo.claim;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalimReconInfo {

    /**
     * 借据号（资方）
     */
    private String loanReceiptNo;

    /**
     * 资金划转交易流水号
     */
    private String serialNo;

    /**
     * 还款交易流水号
     */
    private String transSerial;
    /**
     * 交易日期
     */
    private String repayDate;
    /**
     * 期数
     */
    private String stage;

    private BigDecimal claimAmt;
    private BigDecimal actualClaimAmt;

    /**
     * 实结本金
     */
    private Integer actualRepaidPrincipal;

    /**
     * 实结利息
     */
    private Integer actualRepaidInterest;

    /**
     * 实结保费
     */
    private Integer actualRepaidCharge;

    /**
     * 实结罚息
     */
    private Integer actualRepaidPenalty;

    /**
     * 实结违约金（逾期）
     */
    private Integer actualRepaidBreachOverdue;

    /**
     * 实结违约金（提前结清）
     */
    private Integer actualRepaidBreachEarlySettle;

    /**
     * 实结手续费
     */
    private Integer actualRepaidFee;

    /**
     * 实结总金额
     */
    private Integer actualRepaidTotalAmount;

    /**
     * 减免金额
     */
    private Integer reduAmount;


}
