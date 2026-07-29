package cn.caijiajia.hbloandeal.common.req;

import cn.caijiajia.hbloandeal.common.enums.VCodeScene;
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
@ApiModel("协议支付前置-发送动码请求")
public class SignPaymentSendReq {

    @ApiModelProperty("卡id")
    @NotEmpty(message = "卡id不能为空")
    private String cardId;

    @ApiModelProperty("签约资方")
    private String bank;

    private String assertId;

    @ApiModelProperty("动码使用场景")
    private VCodeScene vCodeScene;

    @ApiModelProperty("借款类型")
    private String lendType;

}
