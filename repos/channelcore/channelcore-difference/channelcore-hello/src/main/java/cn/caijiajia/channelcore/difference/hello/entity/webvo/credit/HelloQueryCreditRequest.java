package cn.caijiajia.channelcore.difference.hello.entity.webvo.credit;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description QueryCreditRequest
 * @date 2020/7/17 3:12 下午
 */
@Data
public class HelloQueryCreditRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -6229462239577317095L;
	@NotBlank(message = "用户id不能为空")
    private String openId;
    @NotBlank(message = "申请请求流水号不能为空")
    private String creditApplyId;
}
