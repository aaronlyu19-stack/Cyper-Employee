package cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;
import org.apache.commons.compress.utils.Lists;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongLendTrialResponse extends RestFulResponseBody{
	private static final long serialVersionUID = -23729667232184583L;
	/** 实际到账金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer receiveAmount;
	/** 应还总金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer repayAmount;
	/** 年利率 **/
	private String yearRate;
	/** 还款计划 **/
	private List<BairongLendTrialRepaymentPlan> repayPlan;
	/**
	 * 借款人所在地区
	 */
	private List<String> loanAreas = Lists.newArrayList();
	
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class BairongLendTrialRepaymentPlan { 
		/**还款周期编号**/
		private Integer periodNo;
		/**当期应还总金额**/
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer repayAmount;
		/**当期应还本金**/
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer repayPrincipal;
		/**当期应还利息**/
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer repayInterest;
		/**当期应还其他费用**/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer repayOtherCharge = 0;
		/**当期应还服务费**/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer repaySvcFee = 0;
		/**当期应还担保费**/
		@Builder.Default
		@JSONField(serializeUsing = MoneyParser.class)
		private Integer repayGuaranteeFee = 0;
		/**到期还款时间(毫秒时)**/
		private Long dueTime;
	}
}
