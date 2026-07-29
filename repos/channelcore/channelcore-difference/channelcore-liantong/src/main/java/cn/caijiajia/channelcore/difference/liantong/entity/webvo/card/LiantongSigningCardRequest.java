package cn.caijiajia.channelcore.difference.liantong.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LiantongSigningCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 112121234530010L;

    @NotBlank(message = "银行编码不能为空")
    private String bankCode;

    @NotBlank(message = "银行户名不能为空")
    private String bankName;

    @NotBlank(message = "银行卡号不能为空")
    private String bankCard;

    @NotBlank(message = "银行预留手机号不能为空")
    private String bankMobile;

    /** 短验业务码 */
    private String verifyBizNo;

    /** 短信验证码 */
    private String verifyCode;
}
