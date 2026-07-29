package cn.caijiajia.channelcore.difference.hello.entity.webvo.card;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description SigningCardRequest
 * @date 2020/7/17 2:18 下午
 */
@Data
public class HelloSigningCardRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563621L;
    @NotBlank(message = "用户id不能为空")
    private String openId;//
    @NotBlank(message = "绑卡流水号不能为空")
    private String memFlowNo;//短信流水号
    @NotBlank(message = "绑卡申请编号不能为空")
    private String cardApplyId;//	卡号
    @NotBlank(message = "短信验证码不能为空")
    private String  smsCode;//短信验证码

}
