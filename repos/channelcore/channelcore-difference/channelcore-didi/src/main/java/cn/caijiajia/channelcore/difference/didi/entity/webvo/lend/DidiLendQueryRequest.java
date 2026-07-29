package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class DidiLendQueryRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 2741838347324719601L;
	/**贷款ID**/
	@NotBlank(message = "贷款ID必填")
	private String loanOrderId;


}
