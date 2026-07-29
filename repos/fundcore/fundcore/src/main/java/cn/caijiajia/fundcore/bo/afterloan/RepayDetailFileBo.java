package cn.caijiajia.fundcore.bo.afterloan;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RepayDetailFileBo {


    private String stageOrderNo;

    private Integer stageNo;

    /**
     * 业务发生日期
     */
    private String bizDate;

    private String repayLabel;
    /**
     * 应还保费
     */
    private Integer dueWarrantyFee;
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
     * 利息减免
     */
    private Integer freeInterest;

    /**
     * 罚息减免
     */
    private Integer freePenalty;
    /**
     * 保费减免
     */
    private Integer freeWarrantyFee;

    /**
     * 提前结清手续费减免
     */
    private Integer freePrepaymentFee;


}
