package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
public class TcfqLendQueryRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 8588443347527850769L;
	/** 合作方用户ID **/
	@NotBlank(message="合作方用户ID必填")
	private String userId;
	/** 第三方订单号 **/
	@NotBlank(message="订单号必填")
	private String thirdOrderNo;
}
