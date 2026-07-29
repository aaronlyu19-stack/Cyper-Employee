package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DidiLendDetailQueryRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 2241838347324719601L;


	/**贷款ID**/
	@NotBlank(message = "滴滴授信ID必填")
	private String applicationId;


	/**贷款ID**/
	@NotBlank(message = "贷款ID必填")
	private String loanOrderId;


}
