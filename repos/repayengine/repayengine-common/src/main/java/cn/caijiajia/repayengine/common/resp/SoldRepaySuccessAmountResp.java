package cn.caijiajia.repayengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 出让订单还款成功总金额查询响应
 * @author Claude Code
 * @date 2026-03-19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单还款成功总金额查询响应")
public class SoldRepaySuccessAmountResp {

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "还款成功总金额(分)")
    private Long totalSuccessAmount;

    @ApiModelProperty(value = "还款成功总条数")
    private Long totalSuccessCount;
}