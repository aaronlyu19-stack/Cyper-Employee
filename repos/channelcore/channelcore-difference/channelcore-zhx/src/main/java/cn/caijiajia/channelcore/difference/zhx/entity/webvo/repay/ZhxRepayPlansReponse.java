package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import java.util.List;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder(builderMethodName = "ZhxRepayPlansReponse")
@NoArgsConstructor
@AllArgsConstructor
public class ZhxRepayPlansReponse extends DefaultResponseBody {
	private static final long serialVersionUID = 1L;

	/** 借据详细 **/
	private List<ZhxDebtDetail> debtDetail;
	
	@Builder
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ZhxDebtDetail {
		/** 三方用户ID **/
	    private String userId;
	    /** 三方借据号 **/
	    private String thirdOrderNo;
	    /** 用户默认还款卡 **/
	    private String cardNo;
	    /** 还款计划明细 **/
	    private List<ZhxPlanDetail> repayPlans;
	    /** 总分期数 **/
	    private Integer totalStage;
	    /** 逾期天数 **/
	    private Integer overDueDays;
	    /** 逾期状态（M0~Mn） **/
	    private String exceedStatus;
	    /** 订单状态（LENDING OVERDUE PAY_OFF） **/
	    private String lendStatus;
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
	    //private Integer orderPrepaymentFee;
	    /** 订单年化利率 **/
	    private String annualFeeRate;
	    /** 放款资方 **/
	    private String bank;
	    /** 放款资金包 **/
	    private String assetId;
	    /** 放款卡 **/
	    private String lendCardNo;
	    /** 月利率(0.02999167) **/
	    private String feeRate; //0.02999167
	    /** 名义年化 **/
	    //private String interestAprRate; //0.205485056452824
	    /** 罚息利率(0.000986) **/
	    private String interestRate; //0.000986
	    /** 启息日 **/
	    private Long startDate;//
	    /** 放款时间 **/
	    private Long lendTime;
	    
	    /** 订单待还总金额 **/
	    private Integer orderLeftAmount;
	    /** 订单待还本金 **/
	    private Integer orderLeftPrincipal;
	    /** 订单待还手续费 **/
	    private Integer orderLeftFee;
	    /** 订单待还担保费 **/
	    private Integer orderLeftWarrantyFee;
	    /** 订单待还罚息 **/
	    private Integer orderLeftInterest;
	    /** 订单待还滞纳金 ***/
	    private Integer orderLeftLateFee;
	    /** 订单待还提前结清违约金 ***/
	    private Integer orderLeftPrepaymentFee;
	}
	
	@Builder
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ZhxPlanDetail {
		/** 第几期 **/
        private Integer periodNo;
        /** 起息日 **/
        private Long startTime;
        /** 结清时间 **/
        private Long payOffTime;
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
        /** 应还款日 **/
        private Long dueTime;
        /** 应还总金额 **/
        private Integer actAmount;
        /** 应还本金 **/
        private Integer actPrincipal;
        /** 应还手续费 **/
        private Integer actFee;
        /** 应还担保费 **/
        private Integer actWarrantyFee;
        /** 应还罚息 **/
        private Integer actInterest;
        /** 应还滞纳金 **/
        private Integer actLateFee;
        /** 应还提前结清违约金 **/
        private Integer actPrepaymentFee;
        /** 借款状态（LENDING  OVERDUE  PAY_OFF） **/
        private String billStatus;
        /** 扣款类型（@see cn.caijiajia.loanproduct.common.constant.DeductTypeEnum） **/
        private String deductType;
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
        private Integer workOrderInterestDownAmount;
        /** 工单调减滞纳金金额 **/
        private Integer workOrderLateFeeDownAmount;
        /** 实际还款日 **/
        private Long repaidAt;
	}
	

	public List<ZhxDebtDetail> getDebtDetail() {
		return debtDetail;
	}

	public void setDebtDetail(List<ZhxDebtDetail> debtDetail) {
		this.debtDetail = debtDetail;
	}
	
}
