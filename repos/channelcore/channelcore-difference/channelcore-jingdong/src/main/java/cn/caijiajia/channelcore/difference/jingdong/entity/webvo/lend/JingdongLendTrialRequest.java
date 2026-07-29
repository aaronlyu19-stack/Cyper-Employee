package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongLendTrialRequest extends JingdongRequestBody {
	
	private static final long serialVersionUID = -1245648490957713035L;
	private String userId;
	@NotBlank(message = "‘申请单号’必填")
	private String applyNo;
	@NotBlank(message = "‘产品id’必填")
	private String productId;
	@NotNull(message = "‘提现金额’必填")
	private Integer paymentAmount;
	@NotBlank(message = "‘贷款期数’必填")
	private String loanPeriod;
	@NotBlank(message = "‘还款方式’必填")
	private String repaymentMethod;
}
