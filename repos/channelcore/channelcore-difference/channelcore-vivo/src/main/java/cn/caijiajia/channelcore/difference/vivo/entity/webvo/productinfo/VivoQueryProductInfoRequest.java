package cn.caijiajia.channelcore.difference.vivo.entity.webvo.productinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class VivoQueryProductInfoRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -8593605498412645414L;
    @NotBlank(message = "vivo用户id不能为空")
    private String openId;

    @NotBlank(message = "用户授信申请案件编号不能为空")
    private String creditRefNo;
}
