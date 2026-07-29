package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * @description: 确认绑卡请求参数
 * @author: wuqingwu
 * @create: 2021/11/25 15:54
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmBindCardReq {

    @ApiModelProperty("绑卡处理流水号")
    @NotBlank(message = "绑卡处理流水号不能为空")
    private String transSerial;

    @ApiModelProperty("验证流水号")
    private String verifySerial;

    @ApiModelProperty("验证序列号")
    private String verifyToken;

    @ApiModelProperty("验证值")
    @NotBlank(message = "验证值不能为空")
    private String verifyValue;

    @ApiModelProperty("扩展域")
    private Map<String,Object> reqExtInfo;

    @ApiModelProperty("借款生命周期,埋点使用")
    private String loanLifeToken;
}
