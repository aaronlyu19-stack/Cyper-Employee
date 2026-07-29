package cn.caijiajia.channelcore.entity.webvo.defaults.Lend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * 分期详情
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPlanResp {
	/** 分期订单号 **/
    private String stagePlanNo;
    /** 第几期 **/
    private Integer stageNo;
    /** 起息日 **/
    private Date startDate;
    /** 借款总金额 **/    
    private Integer amount;
    /** 借款本金 **/
    private Integer principal;
    /** 借款手续费 **/
    private Integer fee;
    /** 借款担保费 **/
    private Integer warrantyFee;
    /** 借款罚息 **/
    private Integer interest;
    /** 借款滞纳金 ***/
    private Integer lateFee;
    /** 借款提前结清违约金 ***/
    private Integer prepaymentFee;
    /** 应还复利 **/
    private Integer compoundInterest;
    /** 应还款日 **/
    private Date repaymentDate;
    /** 扣款类型（@see cn.caijiajia.loanproduct.common.constant.DeductTypeEnum） **/
    private String deductType;
    /** 优惠利息 **/
    private Integer couponFeeDownAmount;
    /** 优惠担保费 **/
    private Integer couponWarrantyFeeDownAmount;
    /** 逾期状态(M0~Mn) **/
    private String exceedStatus;
    /** 借款状态（LENDING  OVERDUE  PAY_OFF） **/
    private String lendStatus;
    /** 逾期天数 **/
    private Integer overDueDays;
    /** 待还金额 **/
    private Integer leftAmount;
    /** 待还本金 **/
    private Integer leftPrincipal;
    /** 待还手续费 **/
    private Integer leftFee;
    /** 待还担保费 **/
    private Integer leftWarrantyFee;
    /** 待还罚息 **/
    private Integer leftInterest;
    /** 待还滞纳金 **/
    private Integer leftLateFee;
    /** 待还提前结清违约金 **/
    private Integer leftPrepaymentFee;
    /** 剩余应还复利 **/
    private Integer leftCompoundInterest;
    /** 已还总金额 **/
    private Integer paidAmount;
    /** 已还本金 **/
    private Integer paidPrincipal;
    /** 已还手续费 **/
    private Integer paidFee;
    /** 已还担保费 **/
    private Integer paidWarrantyFee;
    /** 已还罚息 **/
    private Integer paidInterest;
    /** 已还滞纳金 **/
    private Integer paidLateFee;
    /** 已还提前结清违约金 **/
    private Integer paidPrepaymentFee;
    /** 已还复利 **/
    private Integer paidCompoundInterest;
    /** 实际还款日 **/
    private Date repaidAt;
    ///////  本次新加字段
    /** 工单调减手续费金额 **/
    private Integer workOrderFeeDownAmount;
    /** 工单调减保费金额 **/
    private Integer workOrderWarrantyFeeDownAmount;
    /** 工单调减罚息金额 **/
    private Integer workOrderInterestDownAmount;
    /** 工单调减滞纳金金额 **/
    private Integer workOrderLateFeeDownAmount;
    ///////  本次新加字段结束
    
    /**
     * 调整总金额
     */
    private Integer adjustAmount;
    /**
     * 调整本金
     */
    private Integer adjustPrincipal;
    /**
     * 调整利息
     */
    private Integer adjustFee;
    /**
     * 调整罚息
     */
    private Integer adjustInterest;
    /**
     * 调整滞纳金
     */
    private Integer adjustLateFe;
    /**
     * 调整担保费
     */
    private Integer adjustWarrantyFee;
    /**
     * 调整提前结清手续费
     */
    private Integer adjustPrepaymentFee;
    /**
     * 调整复利
     */
    private Integer adjustCompoundInterest;
    /**
     * 打标类型 SOLD 出让
     */
    private String handleTagType;

    /**
     * 是否出让结清
     * Y 是
     * N 否
     */
    private String soldPayoff;

    /**
     * 出让后结清时间
     */
    private Date soldPayoffTime;

    /**
     * 支付标识
     */
    private String payFlag;

    /**
     * 应还资产管理咨询费
     */
    private Integer amcFee;
    /**
     * 剩余待还资产管理咨询费
     */
    private Integer leftAmcFee;
    /**
     * 已还资产管理咨询费
     */
    private Integer paidAmcFee;
    /**
     * 应返现资产管理咨询费
     */
    private Integer schdTotRebateAmcFee;
    /**
     * 剩余待返现资产管理咨询费
     */
    private Integer leftRebateAmcFee;
    /**
     * 已返现资产管理咨询费
     */
    private Integer rebatedAmcFee;
    /**
     * 调整资产管理咨询费
     */
    private Integer aheadRepayDayAmcFeeDownAmount;
    /**
     * 优惠资产管理咨询费
     */
    private Integer couponAmcFeeDownAmount;
}
