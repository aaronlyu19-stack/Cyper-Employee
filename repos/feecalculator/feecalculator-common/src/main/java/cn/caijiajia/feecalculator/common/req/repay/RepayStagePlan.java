package cn.caijiajia.feecalculator.common.req.repay;

import cn.caijiajia.loan.common.constants.StagePlanStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;

/**
 * @author lujie
 * @desc:还款试算请求参数-分期明细
 * @date 2019-07-08 16:59:52
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("还款试算请求参数-分期明细")
public class RepayStagePlan {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("当前分期数")
    private Integer stageNo;

    @ApiModelProperty("对客年化率")
    private BigDecimal annualFeeRate;

    @ApiModelProperty("资金占用天数: -1表示不根据该字段进行计算，默认为-1")
        private Integer capitalUesDays;

    @ApiModelProperty("分期状态")
    private StagePlanStatus stagePlanStatus;

    @ApiModelProperty("本金")
    private Integer principal;

    @ApiModelProperty("剩余本金")
    private Integer leftPrincipal;

    @ApiModelProperty("利息")
    private Integer fee;

    @ApiModelProperty("剩余利息")
    private Integer leftFee;

    @ApiModelProperty("滞纳金")
    private Integer lateFee;

    @ApiModelProperty("剩余滞纳金")
    private Integer leftLateFee;

    @ApiModelProperty("罚息")
    private Integer interest;

    @ApiModelProperty("剩余罚息")
    private Integer leftInterest;

    @ApiModelProperty("提前结清手续费")
    private Integer earlySettleFee;

    @ApiModelProperty("剩余提前结清手续费")
    private Integer leftEarlySettleFee;

    @ApiModelProperty("保费")
    private Integer warrantyFee;

    @ApiModelProperty("剩余保费")
    private Integer leftWarrantyFee;

    @ApiModelProperty("本息+各类费用总和")
    private Integer amount;

    @ApiModelProperty("剩余本息+各类费用总和")
    private Integer leftAmount;

}
