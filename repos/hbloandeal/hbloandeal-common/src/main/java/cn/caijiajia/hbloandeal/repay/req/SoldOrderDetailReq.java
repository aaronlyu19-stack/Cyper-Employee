package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 出让订单合作机构详情页请求
 *
 * @author hh~~
 * @date 2026-03-20
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单合作机构详情页请求")
public class SoldOrderDetailReq {

    @ApiModelProperty(value = "分期订单号", required = true)
    private String stageOrderNo;

    @ApiModelProperty("总待还金额（分）")
    private Integer totalPendingAmount;

    @ApiModelProperty("页码，默认 1")
    private Integer pageNo;

    @ApiModelProperty("每页条数，默认 20")
    private Integer pageSize;
}
