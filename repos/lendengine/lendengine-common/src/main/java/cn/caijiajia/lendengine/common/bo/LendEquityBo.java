package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 借款权益信息
 *
 * @author 付晓飞
 * @date 2025/6/10 19:40
 */
@Data
@ApiModel(description = "借款权益信息")
public class LendEquityBo {

    @ApiModelProperty(value = "用户uid")
    private String uid;

    @ApiModelProperty(value = "借款订单号")
    private String orderNo;

    @ApiModelProperty(value = "权益产品编码")
    private String equityProductCode;

    @ApiModelProperty(value = "权益订单号")
    private String equityOrderNo;

    @ApiModelProperty(value = "权益价值")
    private Integer equityValue;
}
