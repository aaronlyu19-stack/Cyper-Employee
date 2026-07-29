package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiLendTrialResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 2957366828605301968L;
	/** 贷款ID **/
	private String loanOrderId ;

	/** 借款状态
	 1: 试算成功
	 2: 试算失败
	 3: 处理中 **/
	private int status ;

	/** code码 **/
	private String code ;

	/** 借款信息：包括失败原因 **/
	private String message ;

	/** 贷款总金额汇总信息 **/
	private AmountInfo totalLoanAmountInfo ;

	/** 试算还款计划列表（标识为斜线的为该List中详细参数) **/
	private List<RepayPlan> repayPlanList;

	
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class AmountInfo {
		/** 总金额（分） **/
		private int totalAmount;

		/** 本金（分） **/
		private long principal;

		/** 利息（分） **/
		private long interest;

		/** 本金罚息（分） **/
		private long principalPenalty;

		/** 利息罚息（分） **/
		private long interestPenalty;

		/** 保险费 **/
		private long insuranceFee;

		/** 担保咨询费 **/
		private long guaranteeConsultFee;

		/** 担保费 **/
		private long guaranteeFee;
	}


	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RepayPlan {
		/** 期数 **/
		private int loanNumber ;

		/** 借款信息：包括失败原因 **/
		private String repayPlanBeginDate ;

		/** 计划还款日期 格式yyyy-MM-dd **/
		private String repayPlanEndDate ;

		/** 金额汇总信息 **/
		private AmountInfo loanAmountInfo ;

		/**借款剩余本金，单位分 **/
		private long residualPrincipal ;

	}




}
