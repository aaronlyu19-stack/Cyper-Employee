package cn.caijiajia.payment.common.req.creditcard;

import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 信用卡还款交易
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
public class CreditCardSignCardInfoReq {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("银行预留手机号")
    private String mobile;

    @NotBlank(message = "cardNo 不能为空")
    @ApiModelProperty("储蓄卡号")
    private String cardNo;

    @ApiModelProperty("身份证号")
    private String idNo;

    @ApiModelProperty("真实姓名")
    private String userName;

    @NotNull(message = "channel 不能为空")
    @ApiModelProperty("信用卡还款渠道")
    private CreditCardPayChannel channel;
}
