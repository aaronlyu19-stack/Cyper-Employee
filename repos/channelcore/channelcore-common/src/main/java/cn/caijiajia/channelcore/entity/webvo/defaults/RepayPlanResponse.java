package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanResponse extends DefaultResponseBody {
	private static final long serialVersionUID = -6151838436543314468L;
	/** 三方用户ID **/
    private String userId;
    /** 三方借据号 **/
    private String thirdOrderNo;
    /** 用户默认还款卡 **/
    private String cardNo;
    private Integer canPrepay;
    private Long canPrepayTime;
    /** 还款计划明细 **/
    private List<PlanResponse> repayPlans;
    /** 总分期数 **/
    private Integer totalStage;
    /** 逾期天数 **/
    private Integer overDueDays;
    /** 订单状态 **/
    private String loanStatus;
    ///////////本次新加字段
    /** 数禾借据号 **/
    private String orderNo;
    /** 订单总金额 **/
    private Integer orderAmount;
    /** 订单本金 **/
    private Integer orderPrincipal;
    /** 订单手续费 **/
    private Integer orderFee;
    /** 订单担保费 **/
    private Integer orderWarrantyFee;
    /** 订单罚息 **/
    private Integer orderInterest;
    /** 订单滞纳金 ***/
    private Integer orderLateFee;
    /** 订单提前结清违约金 ***/
    private Integer orderPrepaymentFee;
    /** 订单年化利率 **/
    private Integer annualFeeRate;
    /** 放款资方 **/
    private String bank;
    /** 放款资金包 **/
    private String assetId;
    /** 放款卡 **/
    private String lendCardNo;
    
    private Long firstInterestDate;
    
    private Long createdAt;
    /** 月利率(0.02999167) **/
    private String feeRate; //0.02999167
    
    private String interestAprRate; //0.205485056452824
    /** 罚息利率(0.000986) **/
    private String interestRate; //0.000986
    
    /** 订单待还总金额 **/
    private int orderLeftAmount;
    /** 订单待还本金 **/
    private int orderLeftPrincipal;
    /** 订单待还手续费 **/
    private int orderLeftFee;
    /** 订单待还担保费 **/
    private int orderLeftWarrantyFee;
    /** 订单待还罚息 **/
    private int orderLeftInterest;
    /** 订单待还滞纳金 ***/
    private int orderLeftLateFee;
    /** 订单待还提前结清违约金 ***/
    private int orderLeftPrepaymentFee;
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
     * 权益订单信息
     */
    private EquityOrderInfoVO equityOrderInfo;

    ///////////本次新加字段 结束
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanResponse {
    	/** 第几期 **/
        private Integer periodNo;
        /** 起息日 **/
        private Long startTime;
        /** 结清时间 **/
        private Long payOffTime;
        /** 借款总金额 **/
        private int amount;
        /** 借款本金 **/
        private int principal;
        /** 借款手续费 **/
        private int fee;
        /** 借款担保费 **/
        private int warrantyFee;
        /** 借款罚息 **/
        private int interest;
        /** 借款滞纳金 ***/
        private int lateFee;
        /** 借款提前结清违约金 ***/
        private int prepaymentFee;
        /** 应还款日 **/
        private Long dueTime;
        /** 应还总金额 **/
        private int actAmount;
        /** 应还本金 **/
        private int actPrincipal;
        /** 应还手续费 **/
        private int actFee;
        /** 应还担保费 **/
        private int actWarrantyFee;
        /** 应还罚息 **/
        private int actInterest;
        /** 应还滞纳金 **/
        private int actLateFee;
        /** 应还提前结清违约金 **/
        private int actPrepaymentFee;
        /** 借款状态（LENDING  OVERDUE  PAY_OFF） **/
        private Integer billStatus;
        /** 扣款类型（@see cn.caijiajia.loanproduct.common.constant.DeductTypeEnum） **/
        private String payType;
        /** 还款描述（含本金661.10元，手续费142.56元） **/
        private String remark;
        /** 优惠利息 **/
        private Integer couponFeeDownAmount;
        /** 优惠担保费 **/
        private Integer couponWarrantyFeeDownAmount;
        /** 逾期状态(M0~Mn) **/
        private String exceedStatus;
        /** 借款状态 @see StagePlanStatus**/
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
        /** 总期数 **/
        private Integer totalStage;
        ///////// 本次新加字段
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
        /** 工单调减手续费金额 **/
        private Integer workOrderFeeDownAmount;
        /** 工单调减保费金额 **/
        private Integer workOrderWarrantyFeeDownAmount;
        /** 工单调减罚息金额 **/
        private int workOrderInterestDownAmount;
        /** 工单调减滞纳金金额 **/
        private int workOrderLateFeeDownAmount;
        /** 实际还款日 **/
        private Long repaidAt;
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
    }
}
