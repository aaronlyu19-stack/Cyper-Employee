package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.TransType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 获取交易结果详情请求
 *
 * @date 2021-12-02 13:45
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "获取交易结果详情请求")
public class TransDetailReq {

    @ApiModelProperty(value = "交易类型", example = "USER_PAY")
    @NotNull(message = "transType不能为空")
    private TransType transType;

    @ApiModelProperty(value = "交易流水号")
    @NotBlank(message = "bizSerial不能为空")
    private String bizSerial;

}
