package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayReconInfo {

    /**
     * 借据号（资方）
     */
    private String transId;

    /**
     * 还款流水号
     */
    private String repayNo;

    /**
     * 对账类型
     */
    private String reconType;
    /**
     * 交易金额
     */
    private BigDecimal transAmt;
    /**
     * 交易日期
     */
    private String transDate;
    /**
     * 期数
     */
    private String stage;
    /**
     * 总金额
     */
    private BigDecimal totalAmount;
    /**
     * 还款状态
     */
    private TransResultStatus transStatus;
    /**
     * 原始字符串
     */
    private String originData;

    /**
     * 订单号
     */
    private String stageOrder;

    /**
     * 还款方式
     * 标准文档还款方式：N-正常还款；E-代偿还款；S-提前结清
     * @since 20200907
     */
    private String repayMode;

    private BigDecimal principal;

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

    /**
     * 实打标
     */
    private String actualLabel;
}
