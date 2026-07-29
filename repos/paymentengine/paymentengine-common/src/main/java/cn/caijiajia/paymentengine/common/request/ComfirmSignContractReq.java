package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 确认协议签约请求
 *
 * @author: wuqingwu
 * @create: 2025/04/10 14:17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComfirmSignContractReq {

    /**
     * 签约申请流水号
     *
     */
    @ApiModelProperty("签约申请流水号")
    @NotBlank(message = "签约申请流水号不能为空")
    private String bizSerial;
    /**
     * 验证码
     *
     */
    @NotBlank(message = "验证码不能为空")
    @ApiModelProperty("验证码")
    private String verifyValue;
}
