package cn.caijiajia.fundcore.bo.afterloan;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class StandRepayDetailLogBo {


    private String stageOrderNo;

    private Integer stageNo;

    private String lastIncomeSerial;

    /**
     * 应还保费
     */
    private Integer dueWarrantyFee;

    /**
     * 分期实还总金额
     */
    private Integer realRepayAmount;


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

    /**
     * 入账原始分期请求
     */
    private IncomeNotify.NotifyPlan notifyPlan;

}
