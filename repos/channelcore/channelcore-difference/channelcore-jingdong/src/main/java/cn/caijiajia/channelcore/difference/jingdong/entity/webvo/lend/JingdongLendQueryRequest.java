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
public class JingdongLendQueryRequest extends JingdongRequestBody {
	private static final long serialVersionUID = 361670254992740497L;
	private String userId;
	private String applyNo;
	@NotBlank(message = "‘提现单号’必填")
	private String paymentNo;
	@NotBlank(message = "‘提现时间’必填")
	private String paymentTime;
	@NotBlank(message = "‘产品id’必填")
	private String productId;
	@NotNull(message = "‘提现金额’必填")
	private Integer paymentAmount;
	@NotNull(message = "‘贷款期数’必填")
	private Integer loanPeriod;
}
