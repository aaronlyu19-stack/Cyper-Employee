package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongLendTrialResponse extends JingdongBizInfo {
	private static final long serialVersionUID = 4957366828605301968L;
	private String applyNo ;
	private String repaymentMethod ;
	private String interestRate ;
	private String annualRate ;
	private Integer repaymentTotalAmount ;
	private Integer principal ;
	private Integer interest ;
	private Integer guaranteeAmt;
	private List<JingdongRepaymentPlan> repaymentPlanList;
	private Object realLenderInfo;
	private String agreeExtData;

	/**
	 * 融担费率(年）
	 */
	private String guaranteeAnnualRate;
	/**
	 * 年化利率（单利）
	 */
	private String annualRateSingle;

}
