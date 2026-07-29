package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @description: 银行卡确认无码绑卡
 * @author: wuqingwu
 * @create: 2022/11/16 14:28
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmNoCodeBindCardReq {
    @ApiModelProperty("签约申请流水号")
    @NotBlank(message = "签约申请流水号不能为空")
    private String bizSerial;
}
