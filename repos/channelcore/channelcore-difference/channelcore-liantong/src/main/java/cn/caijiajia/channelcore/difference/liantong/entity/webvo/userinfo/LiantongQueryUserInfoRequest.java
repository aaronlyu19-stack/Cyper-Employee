package cn.caijiajia.channelcore.difference.liantong.entity.webvo.userinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongQueryUserInfoRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -699936097872645414L;
    @NotBlank(message = "授信流水号不能为空")
    private String creditNo;

    private String hzfCreditNo;
}
