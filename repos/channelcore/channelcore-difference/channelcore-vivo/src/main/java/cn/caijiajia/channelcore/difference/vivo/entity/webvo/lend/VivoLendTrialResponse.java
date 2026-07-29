package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoLendTrialResponse extends RestFulResponseBody{
	private static final long serialVersionUID = 4997598915888518194L;
	////////////// 忽略非必填
    /** 金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer transAmt;
	/** 分期数 **/
	private Integer installTotalCnt;
	/** 首次还款日 **/
	private String firstRepaymentDate;
	/** 首次应还金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer firstRepaymentAmt;
	/** 日利率 **/
	private String dayInterest;
	/** 总共应还金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer allShouldRepayAmt;
	/** 总利息 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer interest;
	/** 年利率 **/
	private String yearInterestRate;
	/** 还款计划明细 **/
	private Map<String,ArrayList<VivoLendTrialRepaymentPlan>> trialRepayPlanList;
	/** 资方所在区域 **/
	private List<String> bankAreas;
	

	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class VivoLendTrialRepaymentPlan {
		/** 总期数 **/
		private Integer installTotalCnt ;
		/** 当期期数 **/
		private Integer installCnt ;
		/** 应还总金额 **/
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer totalAmt ;
		/** 实还总金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer actualTotalAmt = 0 ;
		/** 减免总金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer reductionTotalAmt = 0 ;
		/** 应还本金金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer payPrincipalAmt = 0;
		/** 实还本金金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer actualPayPrincipalAmt = 0;
		/** 减免本金金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer reductionPrincipalAmt = 0;
		/** 应还利息金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer payInteAmt = 0;
		/** 实还利息金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer actualPayInteAmt = 0;
		/** 实还利息金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer reductionInteAmt = 0;
		/** 应还罚息金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer payFineInteAmt = 0;
		/** 实还罚息金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer actualPayFineInteAmt = 0;
		/** 减免罚息金额 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer reductionFineInteAmt = 0;
		/** 应还手续费 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer payFee = 0;
		/** 实还手续费 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer actualPayFee = 0;
		/** 减免手续费 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer reductionFee = 0;
		/** 应还其他费用 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer payOtherAmt = 0;
		/** 实还其他费用 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer actualPayOtherAmt = 0;
		/** 减免其他费用 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer reductionOtherAmt = 0;
		/** 溢缴款 **/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer overpayment = 0;
		/** 借款金额 **/
		@Builder.Default
		private String payOffFlag = "N";
		/** 还款日期 **/
		private String billDay ;
		private String payDate ;
		/** 还款状态**/
		@Builder.Default
		private String payStatus = "00";
	}
	
}
