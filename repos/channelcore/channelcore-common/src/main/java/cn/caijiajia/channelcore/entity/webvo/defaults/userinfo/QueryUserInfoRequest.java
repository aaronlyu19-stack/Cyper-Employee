package cn.caijiajia.channelcore.entity.webvo.defaults.userinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class QueryUserInfoRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1266514798556197L;
	@NotBlank(message = "用户id不能为空")
	private String userId;
	@NotBlank(message = "申请请求流水号不能为空")
	private String applyNo;

}
