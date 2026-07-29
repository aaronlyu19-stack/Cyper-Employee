package cn.caijiajia.repayengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 还款订单
 *
 * @author: wuqingwu
 * @create: 2025/02/27 13:44
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayOrderInfo {

    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    private String stageOrderNo;

}
