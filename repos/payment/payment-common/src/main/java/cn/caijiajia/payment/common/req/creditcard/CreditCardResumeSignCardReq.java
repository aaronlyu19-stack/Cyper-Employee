package cn.caijiajia.payment.common.req.creditcard;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 信用卡还款交易签约短信验证
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class CreditCardResumeSignCardReq {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank(message = "seqNo 不能为空")
    @ApiModelProperty("短信验证流水号")
    private String seqNo;

    @NotBlank(message = "vcode 不能为空")
    @ApiModelProperty("验证码")
    private String vcode;

    @NotNull(message = "channel 不能为空")
    @ApiModelProperty("信用卡还款渠道")
    private CreditCardPayChannel channel;
}
