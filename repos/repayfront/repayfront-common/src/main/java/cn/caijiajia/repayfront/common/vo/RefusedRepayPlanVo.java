package cn.caijiajia.repayfront.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author zengxiaojie
 * @date 2019/7/1
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "拒绝的分期计划描述")
public class RefusedRepayPlanVo {

    @ApiModelProperty(name = "订单号")
    private String orderNo;

    @ApiModelProperty(name = "资金方")
    private String assetId;

    @ApiModelProperty(name = "所属资方")
    private String bank;

    @ApiModelProperty(name = "分期号")
    private String planNo;

    @ApiModelProperty(name = "置灰code")
    private int code;

    @ApiModelProperty(name = "置灰信息")
    private String msg;

    @ApiModelProperty(name = "置灰标记")
    private String tag;
}
