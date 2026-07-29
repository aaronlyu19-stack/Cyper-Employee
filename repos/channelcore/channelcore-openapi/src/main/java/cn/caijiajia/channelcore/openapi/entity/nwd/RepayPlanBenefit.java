package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 权益账单还款计划明细
 */
@Getter
@Setter
public class RepayPlanBenefit {

    /**
     * 本期期次，如：1,2, ...
     */
    private Integer index;

    /**
     * 当期状态
     * 0-未付款
     * 1-已付款
     */
    private Integer state;

    /**
     * 本期应还总金额，单位：分
     */
    private Integer totalAmount;

    /**
     * 本期剩余待还金额，单位：分
     */
    private Integer remainAmount;

    /**
     * 本期首次发起批扣时间，格式 YYYY-MM-DD HH:mm:ss
     */
    private String autoPayTime;

    /**
     * 本期最后支付日期（超出展示为逾期），格式 YYYY-MM-DD HH:mm:ss
     */
    private String planRepayTime;

    /**
     * 实际付款时间，格式 YYYY-MM-DD HH:mm:ss
     * 当state = 1时必传
     */
    private String repayTime;

    /**
     * 实际付款金额，单位：分
     * 当state = 1时必传
     */
    private Integer repayAmount;

    /**
     * 退款时间，格式 YYYY-MM-DD HH:mm:ss
     */
    private String refundDate;

    /**
     * 退款总金额，单位：分
     */
    private Integer refundAmount;

}