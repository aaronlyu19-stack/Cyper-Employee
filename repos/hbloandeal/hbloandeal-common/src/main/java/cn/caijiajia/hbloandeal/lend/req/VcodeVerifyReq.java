package cn.caijiajia.hbloandeal.lend.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "验证动码请求参数")
public class VcodeVerifyReq {

    @ApiModelProperty("验证码发送场景, 包括新绑卡、切换卡、借款、还款、补签协议支付等场景")
    private String scene;

    @NotNull(message = "seqNo 不能为空")
    @ApiModelProperty("seqNo")
    private String seqNo;

    @NotNull(message = "vcode 不能为空")
    @ApiModelProperty("vcode码")
    private String vcode;

    @ApiModelProperty("资方token")
    private String bankInfoToken;

    @ApiModelProperty("资方token")
    private String loanLifeToken;

    @ApiModelProperty("资方")
    private String banks;

    @ApiModelProperty("手机号")
    private String mobile;

}
