package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author xun.wang
 * @description BindCardRequest
 * @date 2020/7/17 11:26 上午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class DxmQuerySmsCodeVerifyResultRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -2733970830248461563L;

    @NotBlank(message = "用户id不能为空")
    private String userId;

    @NotBlank(message = "绑卡短信流水号")
    private String seqNo;
   
    @NotBlank(message = "手机号码")
    private String mobile;

}
