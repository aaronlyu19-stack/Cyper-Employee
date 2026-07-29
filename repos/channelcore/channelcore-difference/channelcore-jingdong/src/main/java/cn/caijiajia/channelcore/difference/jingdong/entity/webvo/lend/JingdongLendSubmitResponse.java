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
public class JingdongLendSubmitResponse extends JingdongBizInfo {
	private static final long serialVersionUID = 4968754042242660975L;
	private String mhtPaymentNo;
	private String paymentNo;
	private String applyNo;
	private String paymentStatus;
	private String paymentTime;
	private Integer paymentAmount;
	private Integer loanTotalAmount;
	private Integer loanSurplusAmount;
	private String expiryTime;
	private List<JingdongRepaymentPlan> repaymentPlanList;
	private Object realLenderInfo;
	/**
	 * 融担费率(年）
	 */
	private String guaranteeAnnualRate;
	/**
	 * 年化利率（单利）
	 */
	private String annualRateSingle;
}
