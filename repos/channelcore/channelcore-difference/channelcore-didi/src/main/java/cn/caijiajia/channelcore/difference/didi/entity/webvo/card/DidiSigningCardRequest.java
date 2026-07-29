package cn.caijiajia.channelcore.difference.didi.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DidiSigningCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 212121234530010L;

    @NotBlank(message = "授信申请ID不能为空")
    private String applicationId;

    @NotBlank(message = "用户短信验证码不能为空")
    private String smsCode;

    @NotBlank(message = "用户姓名不能为空")
    private String name;

    @NotBlank(message = "用户身份证信息不能为空")
    private String idNo;

    @NotBlank(message = "银行卡号不能为空")
    private String bankCardNo;

    @NotBlank(message = "用户手机号码不能为空")
    private String mobile;

    @NotBlank(message = "绑卡流水号不能为空")
    private String instructionId;
}
