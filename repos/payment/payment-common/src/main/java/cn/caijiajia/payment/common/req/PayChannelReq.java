package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;

@Data
public class PayChannelReq {

    @ApiModelProperty(value = "支付渠道编码")
    @NotBlank(message = "支付渠道编码不能为空")
    @Length(max = 64,message = "payChannel长度不能超过64个字符")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "支付渠道名称")
    @NotBlank(message = "支付渠道名称不能为空")
    @Length(max = 128,message = "payChannelName长度不能超过128个字符")
    private String payChannelName;
}
