package cn.caijiajia.channelcore.difference.ppd.entity.mqdto;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.annotation.JSONField;

import cn.caijiajia.channelcore.facade.AbstractSerializable;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.utils.MoneyParser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Builder
@Getter
@Setter
public class PPdRepayPlanNotifyBo extends AbstractSerializable  implements Request{
	private static final long serialVersionUID = -936874739343796104L;
	/** 进件的order_no **/
	@JSONField(name="order_no")
	private String orderNo;
	/** 确认用款 loan_no **/
	@JSONField(name="loan_no")
	private String loanNo;
	/** 银行名称 **/
	@JSONField(name="open_bank")
	private String openBank;
	/** 银行卡号 **/
	@JSONField(name="bank_card")
	private String bankCard;
	/** 可提前全部结清的开始时间 **/
	@JSONField(name="can_prepay_time")
	private Long canPrepayTime;
	/** 是否支持提前全部结清 **/
	@JSONField(name="can_prepay")
	private Integer canPrepay;
	/** 还款计划列表 **/
	@JSONField(name="repayment_plan")
	private List<PPdRepayPlanNotifyBo.PlanInfo> repaymentPlan;
	@JSONField(name = "order_rate")
	private Float orderRate;

	@Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanInfo {
		/**期数**/
		@JSONField(name="period_no")
		private Integer periodNo;
		/**到期时间**/
		@JSONField(name="due_time")
		private Long dueTime;// 到期时间，时间戳
		/**还款总金额
		 * 应该还的金额
				1.逾期后，需要加入逾期费用
				2.注意：当该期完成还款后，该金额与之前保持一致，不要传0**/
		@JSONField(name="amount" , serializeUsing = MoneyParser.class)
		private Integer amount;
		/**本期应还本金**/
		@JSONField(name="principal_amount", serializeUsing = MoneyParser.class)
		private Integer principalAmount;
		/**应还息费
		 * 用户本期应还金额，包含的应还息费，为应还本金产生的利息**/
		@JSONField(name="interest_fee", serializeUsing = MoneyParser.class)
		private Integer interestFee;
		/**应还总逾期费
		 * 本期若逾期，产生的本期应还总逾期费用，如：应还总逾期费用=机构资方应还罚息+机构自身应还罚息 …**/
		@JSONField(name="overdue_fee", serializeUsing = MoneyParser.class)
		private Integer overdueFee;
		/**应还逾期费明细列表
			 * 单位：元，形如{“10”:10,”20”:5}格式，key表示费用类型，value表示具体费用，如果没有费用，可以传{}
					费用类型：10:机构资方罚息20:机构自身罚息
					计算规则：应还总逾期费用=机构资方应还罚息+机构自身应还罚息 …
					若罚息费用类型不足，可联系我方添加**/
		@JSONField(name="overdue_list")
		private Map<String,Object> overdueList;
		/**应还其他费用
		   * 用户本期应还金额，包含的其他应还费用**/
		@JSONField(name="other_fee", serializeUsing = MoneyParser.class)
		private Integer otherFee;
		/**已还金额
		 *   当机构有扣款发生的时候，必传。保留小数点后4位，单位：元**/
		@JSONField(name="paid_amount", serializeUsing = MoneyParser.class)
		private Integer paidAmount;
		/**本期已还本金**/
		@JSONField(name="paid_principal_amount", serializeUsing = MoneyParser.class)
		private Integer paidPrincipalAmount;
		/**已还息费
		 *  用户本期已还金额，包含的息费，为已还本金产生的已还利息**/
		@JSONField(name="paid_interest_fee", serializeUsing = MoneyParser.class)
		private Integer paidInterestFee;
		/**已还逾期费
		 *   本期若逾期，本期已还总逾期费用，如：已还总逾期费用=机构资方已还罚息+机构自身已还罚息 …**/
		@JSONField(name="paid_overdue_fee", serializeUsing = MoneyParser.class)
		private Integer paidOverdueFee;
		/**已还逾期费明细列表
		 *    单位：元，形如{“10”:10,”20”:5}格式，key表示费用类型，value表示具体费用，如果没有费用，可以传{}
				费用类型：10:机构资方罚息20:机构自身罚息
				计算规则：已还总逾期费用=机构资方已还罚息+机构自身已还罚息 …
				若罚息费用类型不足，可联系我方添加**/
		@JSONField(name="paid_overdue_list")
		private Map<String,Object> paidOverdueList;
		/**已还其他费用
		 *    用户本期已还金额，包含的其他已还费用**/
		@JSONField(name="paid_other_fee", serializeUsing = MoneyParser.class)
		private Integer paidOtherFee;
		/**减免费用
		 *    用户本期减免费用**/
		@JSONField(name="waiver_fee", serializeUsing = MoneyParser.class)
		private Integer waiverFee;
		/**减免明细列表
		 *    单位：元，形如{“10”:10,”20”:5}格式，key表示费用类型，value表示具体费用，如果没有费用，可以传{}
				费用类型：10:本金减免；20:利息减免；30：罚息减免；40：其他费用减免；50：融单费减免
				若费用类型不足，可联系我方添加**/
		@JSONField(name="waiver_fee_list")
		private Map<String,Object> waiverFeeList;
		/**账单状态
		 *   1未到期；2已还款；3逾期**/
		@JSONField(name="bill_status")
		private Integer billStatus;
		/**结清类型
		 *   1：提前结清；2：逾期减免结清；3：其它，默认为3**/
		@JSONField(name="settle_type")
		private Integer settleType;
		/**支持的还款方式类型
		 *   机构当前支持的还款方式，
				1=主动还款；2=跳转H5；4=银行代扣；8=跳转支付宝还款
				除了3,7,11,15外，支持以上数字的其他组合，例如：5= 1+4同时支持主动还款和银行代扣；6=2+4同时支持跳转H5和银行代扣；**/
		@JSONField(name="pay_type")
		@Builder.Default
		private Integer payType = 5;
		/**还款成功时间
		 *   时间戳，秒。机构发生扣款，且扣款成功时的时间，包括部分还款**/
		@JSONField(name="success_time")
		private Long successTime;
		/**可以还款时间
		 *    时间戳，秒，当期最早可以还款的时间**/
		@JSONField(name="can_repay_time")
		private Long canRepayTime;
		/**描述
		 *    当期还款金额的相关描述，需可读。
                                   例如：含本金473.10元，利息&手续费172.40元，初审费15.00元，逾期费20.00元**/
		@JSONField(name="remark")
		private String remark;
		/**是否可以展期
		 *    支持展期时传递，必须传1。否则传0或不传**/
		@JSONField(name="is_able_defer")
		private Integer isAbleDefer;
	}
}
