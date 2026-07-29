package cn.caijiajia.repayengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * REQ-34526 RE大表治理：分期计划项查询结果 Vo。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentStagePlanItemArchiveVo {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("还款单流水号")
    private String repaymentBillNo;

    @ApiModelProperty("分期计划编号")
    private String stagePlanNo;

    @ApiModelProperty("期次")
    private Short stageNo;

    @ApiModelProperty("订单号")
    private String stageOrderNo;

    @ApiModelProperty("金额（分）")
    private Integer amount;

    @ApiModelProperty("创建时间")
    private Date createAt;

    @ApiModelProperty("创建人")
    private String createBy;

    @ApiModelProperty("更新时间")
    private Date updateAt;

    @ApiModelProperty("更新人")
    private String updateBy;
}