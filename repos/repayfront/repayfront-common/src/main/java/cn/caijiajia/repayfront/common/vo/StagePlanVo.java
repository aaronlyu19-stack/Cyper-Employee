package cn.caijiajia.repayfront.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * Created by zengxiaojie on 2019/7/1.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "分期数据")
public class StagePlanVo {

    /**
     * 分期计划号
     */
    @ApiModelProperty(name = "分期计划号")
    private String planNo;

    /**
     * 分期数
     */
    @NotNull(message = "分期数不能为空")
    @ApiModelProperty(name = "分期数")
    private Integer stageNo;

    /**
     * 应还总金额（以试算结果为准）
     */
    @ApiModelProperty(name = "应还总金额（以试算结果为准）")
    private Integer leftAmount;

    /**
     * 用户实际还款后剩余本金
     */
    @ApiModelProperty(name = "用户实际还款后剩余本金（以试算结果为准）")
    private Integer leftPrincipalAfterRepay;

    /**
     * 还款总金额
     */
    @ApiModelProperty(name = "还款总金额")
    private Integer repayAmount;

    /**
     * 还款利息
     */
    @ApiModelProperty(name = "还款本金")
    private Integer principal;

    /**
     * 还款利息
     */
    @ApiModelProperty(name = "还款利息")
    private Integer fee;

    /**
     * 还款担保费
     */
    @ApiModelProperty(name = "还款担保费")
    private Integer warrantyFee;

    /**
     * 还款担保费（内部）
     */
    @ApiModelProperty(name = "还款担保费（内部）")
    private Integer warrantyFeeIn;
    /**
     * 还款担保费（外部）
     */
    @ApiModelProperty(name = "还款担保费（外部）")
    private Integer warrantyFeeOut;

    /**
     * 还款提前结清手续费
     */
    @ApiModelProperty(name = "还款提前结清手续费")
    private Integer earlySettleFee;

}
