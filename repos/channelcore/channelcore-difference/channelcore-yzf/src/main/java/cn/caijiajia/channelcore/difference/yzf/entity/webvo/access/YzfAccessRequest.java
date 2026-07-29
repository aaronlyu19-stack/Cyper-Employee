package cn.caijiajia.channelcore.difference.yzf.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class YzfAccessRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 7094632724385882034L;
	@NotBlank(message = "身份证MD5不能为空")
    private String idNo;
    @NotBlank(message = "手机号MD5不能为空")
    private String mobileNo;
    @NotBlank(message = "用户ID不能为空")
    private String userId;
    private String productId;
    private String name;


}
