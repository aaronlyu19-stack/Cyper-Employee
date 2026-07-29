package cn.caijiajia.payment.service.creditcardrepay.bo.input;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 平安壹钱包协议支付签约短信验证
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class CreditCardResumeSignCardInput {

    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 短信验证令牌号
     */
    @NotBlank(message = "seqNo 不能为空")
    private String seqNo;

    /**
     * 验证码
     */
    @NotBlank(message = "vcode 不能为空")
    private String vcode;

    @NotNull(message = "channel 不能为空")
    private CreditCardPayChannel channel;
}
