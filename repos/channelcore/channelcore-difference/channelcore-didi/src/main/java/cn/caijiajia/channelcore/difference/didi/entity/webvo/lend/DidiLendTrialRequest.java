package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiLendTrialRequest extends RestFulRequestBody{
	
	private static final long serialVersionUID = -2245648490957713035L;

	@NotBlank(message = "滴滴授信ID不能为空")
	private String applicationId;

	private String loanOrderId;

	@NotNull(message = "贷款金额，单位分不能为空")
	private Integer loanAmount;

	@NotNull(message = "贷款总期数不能为空")
	private Integer totalInstallment;

	@NotNull(message = "还款类型：1 等额本金；2 等额本息；3 先息后本不能为空")
	private Integer InterestType;

//	@NotBlank(message = "贷款利率/天：整数存储，放大100万倍，例如天利息万分子3，则是300不能为空")
	private Integer loanRating;

//	@NotBlank(message = "罚息费率/天：整数存储，放大100万倍，例如天利息万分子6，则是600不能为空")
	private Integer penaltyInterestRate;
}
