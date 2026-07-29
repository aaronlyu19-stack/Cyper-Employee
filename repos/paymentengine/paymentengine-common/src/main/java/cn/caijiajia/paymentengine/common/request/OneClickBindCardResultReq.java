package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/16 16:47
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OneClickBindCardResultReq {

    @ApiModelProperty("提交申请流⽔号")
    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;
}
