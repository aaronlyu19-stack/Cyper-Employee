package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/05/20 13:52
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardResultReq {


    @ApiModelProperty("绑卡处理流水号")
    @NotBlank(message = "绑卡处理流水号不能为空")
    private String transSerial;

//    @ApiModelProperty("验证流水号")
//    private String verifySerial;

}
