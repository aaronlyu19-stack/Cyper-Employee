package cn.caijiajia.paymentengine.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @program paymentcore-parent
 * @description: 打款结果查询请求
 * @author: moruihai
 * @create: 2019/04/16 18:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("打款结果查询请求参数")
public class DepositResultReq {
    @ApiModelProperty("请求序列号")
    @NotNull(message = "bizSerial 不能为空")
    private String bizSerial;
}
