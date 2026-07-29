package cn.caijiajia.paymentengine.common.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("打款接口响应参数")
public class DepositResp {
    @ApiModelProperty("申请编号")
    private String applyNo;

    @ApiModelProperty("处理状态")
    private String handleStatus;

    @ApiModelProperty("处理说明，⼀般是失败原因")
    private String handleDesc;

}
