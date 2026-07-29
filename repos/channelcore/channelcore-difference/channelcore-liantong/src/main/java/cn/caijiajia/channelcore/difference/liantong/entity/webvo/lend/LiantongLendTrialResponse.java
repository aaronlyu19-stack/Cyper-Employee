package cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongLendTrialResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 4957366828605301968L;
	/** 试算日期 **/
	private String trialDate ;
	/** 综合利率 **/
	private String comInterestRate ;
	/** 综合利率类型 **/
	private String comInterestType ;
	/** 分期利率 **/
	private String interestRate ;
	/** 利率类型 **/
	private String interestType ;
	/** 保费费率 **/
	private String policyRate ;
	/** 保费费率类型 **/
	private String policyRateType ;
	/** 担保费费率 **/
	private String guRate ;
	/** 担保费费率类型 **/
	private String guRateType ;
	/** 总本金 **/
	private String totalPrincipal ;
	/** 总利息 **/
	private String totalInterest ;
	/** 总保费 **/
	private String totalCharge ;
	/** 总担保费 **/
	private String totalGuFee ;
	/** 如果试算成功，Json格式数组 **/
	private List<LiantongInstallment> installmentList ;
	/** 支付验证方式  可多选 多个方式以 逗号分隔 **/
	private String payCheckType ;
	/** LPR **/
	private String lprRate ;
	/** 年计数日 **/
	private String daysCount ;
	/** 实际资金方中文名称 **/
	private String realFundName ;
	
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class LiantongInstallment {
		/** 分期本金 **/
		private String principal ;
		/** 分期利息 **/
		private String interest ;
		/** 分期服务费（分期保费） **/
		@Builder.Default
		private String charge = "0";
		/** 分期担保费 **/
		private String guFee ;
		/** 约定还款日 **/
		private String agreedRepayDate ;
		/** 最晚还款日 **/
		private String latestRepayDate ;
		/** 当期期数 **/
		private String installmentNo ;
		/** 优惠本金 **/
		@Builder.Default
		private String freePrincipal = "0";
		/** 优惠利息 **/
		@Builder.Default
		private String freeInterest = "0";
		/** 是否优惠 **/
		@Builder.Default
		private String isPreferential = "1";
	}
}
