package cn.caijiajia.channelcore.entity.webvo.defaults.card;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultCardRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 1121212300121000L;

    @NotBlank(message = "银行编码不能为空")
    private String bankCode;

    @NotBlank(message = "银行户名不能为空")
    private String bankName;

    @NotBlank(message = "银行卡号不能为空")
    private String bankCard;

    @NotBlank(message = "银行预留手机号不能为空")
    private String bankMobile;
}
