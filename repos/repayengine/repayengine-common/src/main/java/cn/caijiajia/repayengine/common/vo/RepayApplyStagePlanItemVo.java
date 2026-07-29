package cn.caijiajia.repayengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * REQ-34526 RE大表治理：分期计划项查询视图对象。
 */
@Getter
@Setter
public class RepayApplyStagePlanItemVo {

    @ApiModelProperty("还款申请流水号")
    private String repayApplyNo;

    @ApiModelProperty("分期编号")
    private String stagePlanNo;

    @ApiModelProperty("期次")
    private Short stageNo;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

    @ApiModelProperty("金额（分）")
    private Integer amount;
}