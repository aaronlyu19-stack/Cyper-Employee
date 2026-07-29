package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongLendResultNotifyBo extends JingdongRequestBody {
    private static final long serialVersionUID = 8648405618655943861L;
	private String mhtPaymentNo;
	private String paymentNo;
	private String applyNo;
	private String paymentStatus;
	private String bizCode ;
	private String bizMsg ;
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
