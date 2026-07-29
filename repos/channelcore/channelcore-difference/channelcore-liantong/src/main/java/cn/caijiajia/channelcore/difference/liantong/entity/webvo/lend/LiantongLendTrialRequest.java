package cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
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
public class LiantongLendTrialRequest extends RestFulRequestBody{
	
	private static final long serialVersionUID = -1245648490957713035L;
	/**分期期数**/
	@NotBlank(message = "‘分期期数’必填")
	private String installmentNo;
	/**借款金额**/
	@NotBlank(message = "‘借款金额’必填")
	private String loanAmount;
	/**授信流水号**/
	@NotBlank(message = "‘授信流水号’必填")
	private String creditNo;
	/**还款方式**/
	@NotBlank(message = "‘还款方式’必填")
	private String repayWay;
	/**资金方编码**/
	@NotBlank(message = "‘资金方编码’必填")
	private String fundCode;
	/**券Id**/
	private String vouchersId;
}
