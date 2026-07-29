package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月26日6:10 下午
 * @Description:
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "失败To成功、成功To失败、失败To结清、成功To结清")

public class RepairBo {

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty(value = "订单号")
    @NotBlank(message = "orderNo不能为空")
    private String oderNo;

    @ApiModelProperty(value = "LENDING成功|FAILED失败")
    @NotBlank(message = "oldOrderStatus不能为空")
    private String oldOrderStatus;

    @ApiModelProperty(value = "LENDING成功|FAILED失败|PAY_OFF结清")
    @NotBlank(message = "newOrderStatus不能为空")
    private String newOrderStatus;


    @ApiModelProperty(value = "修复失败原因，返回时使用")
    private String failReason;

}
