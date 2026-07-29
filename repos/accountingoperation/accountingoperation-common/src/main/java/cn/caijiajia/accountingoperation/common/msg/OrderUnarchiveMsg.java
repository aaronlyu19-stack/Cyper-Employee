package cn.caijiajia.accountingoperation.common.msg;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 订单解除归档消息体
 *
 * @author: wuqingwu
 * @create: 2025/09/08 15:50
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "订单解除归档消息体")
public class OrderUnarchiveMsg {

    @ApiModelProperty("用户标识")
    private String uid;
    @ApiModelProperty("订单号")
    private String orderNo;
}
