package cn.caijiajia.channelcore.difference.bairong.entity.webvo.userinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class BairongQueryUserInfoRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -699936097872645414L;
    @NotNull(message = "平台授信流水号")
    private Integer applyId;
}
