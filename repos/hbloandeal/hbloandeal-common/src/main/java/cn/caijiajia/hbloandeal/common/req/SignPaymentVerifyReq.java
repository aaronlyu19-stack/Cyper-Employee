package cn.caijiajia.hbloandeal.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotEmpty;

/**
 * 协议支付前置-动码验证请求
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("协议支付前置-动码验证请求")
public class SignPaymentVerifyReq {

    @ApiModelProperty("动码流水")
    @NotEmpty(message = "动码流水不能为空")
    private String seqNo;

    @ApiModelProperty("动码")
    @NotEmpty(message = "动码不能为空")
    private String vcode;

    @ApiModelProperty("资方")
    @NotEmpty(message = "资方不能为空")
    private String assertBank;
}
