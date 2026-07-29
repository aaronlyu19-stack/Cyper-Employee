package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.loan.PlanStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 还款入账明细
 *
 * @author: wuqingwu
 * @create: 2025/02/17 11:52
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayIncomeDetailBO {
    /**
     * 外部订单号，用于唯一标识一笔贷款订单。
     */
    private String channelLoanId;
    /**
     * 内部订单号，用于唯一标识一笔贷款订单。
     */
    private String orderNo;
    /**
     * 内部分期号
     */
    private String stagePlanNo;
    /**
     * 期数，表明当前还款对应的是第几期。
     */
    private Integer stageNo;
    /**
     * 本次还款成功金额，单位为分。
     */
    private Integer repayAmount;
    /**
     * 本次成功还款本金，单位为分。
     */
    private Integer repayPrincipal;
    /**
     * 本次成功还款利息，单位为分。
     */
    private Integer repayInterest;
    /**
     * 本次成功还款保费，单位为分。
     */
    private Integer repayGuaranteeFee;
    /**
     * 本次成功还款罚息，单位为分。
     */
    private Integer repayPen;
    /**
     * 本次成功还款提前结清手续费，单位为分。
     */
    private Integer repayPrepaymentFee;
    /**
     * 减免利息
     */
    private Integer reduceInterest;
    /**
     * 减免担保费
     */
    private Integer reduceGuaranteeFee;
    /**
     * 减免罚息
     */
    private Integer reducePen;
    /**
     * 本次成功时间
     */
    private Date repayDate;
    /**
     * 本次成功时间戳
     */
    private Long repayDateStamp;

    /**
     * 调整本金
     */
    private Integer changePrinciple;

    /**
     * 调整利息
     */
    private Integer changeInterest;

    /**
     * 调整罚息
     */
    private Integer changePen;

    /**
     * 调整保费
     */
    private Integer changeGuaranteeFee;

    /**
     * 调整提前结清手续费
     */
    private Integer changeEarlySettleFee;

    /**
     * 分期状态
     */
    private String planStatus;
}
