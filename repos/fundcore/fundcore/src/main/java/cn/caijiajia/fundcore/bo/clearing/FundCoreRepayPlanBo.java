package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundCoreRepayPlanBo {


    private String uid;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 应还款日
     */
    private Date agreedRepayDate;

    /**
     * 资方
     */
    private String fund;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 分期
     */
    private Integer stageNo;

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
     * 实结违约金(逾期)
     */
    private Integer actualRepaidBreachOverdue;

    /**
     * 实结违约金(提前结清)
     */
    private Integer actualRepaidBreachEarlySettle;

    /**
     * 实结手续费
     */
    private Integer actualRepaidFee;

    /**
     * 实结总额
     */
    private Integer actualRepaidTotalAmount;

    /**
     * 实结标
     */
    private String actualLabel;

    /**
     * 实结日期
     */
    private String lastActualRepaidDate;

    /**
     * 实结前值
     */
    private Integer beforeActualAmount;
}
