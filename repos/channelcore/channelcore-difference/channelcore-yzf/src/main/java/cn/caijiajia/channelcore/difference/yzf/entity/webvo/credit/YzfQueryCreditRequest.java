package cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class YzfQueryCreditRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -699936097872645414L;
	@NotBlank(message = "用户id不能为空")
    private String userId;
    @NotBlank(message = "申请请求流水号不能为空")
    private String applyNo;
}
