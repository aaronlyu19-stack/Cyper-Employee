package cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongLendTrialRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -6509928938884097816L;
	/** 平台授信流水号 **/
	@NotNull(message = "‘平台授信流水号’必填")
	private Integer applyId;
	/** 借款金额（元） **/
	@NotNull(message = "‘借款金额’必填")
	private Double loanAmount;
	/** 借款周期（月） **/
	@NotNull(message = "‘借款周期’必填")
	private Integer loanPeriod;
}
