package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.*;

import java.math.BigDecimal;
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MarginReconInfo {
    /**
     * 对账类型
     */
    private String reconType;

    /**
     * 借款状态
     */
    private TransResultStatus transStatus;

    /**
     * 借据号
     */
    private String transId;

    /**
     * 借款金额
     */
    private BigDecimal transAmt;

    /**
     * 申请日期, yyyyMMdd
     */
    private String transDate;

    /**
     * 原始字符串，经过BASE64编码
     */
    private String originData;



    private String orderNo;

    private Integer stage;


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
