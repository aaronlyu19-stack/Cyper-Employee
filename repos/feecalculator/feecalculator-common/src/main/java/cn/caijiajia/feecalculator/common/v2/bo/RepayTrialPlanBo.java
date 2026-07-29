package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.v2.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2019-09-03 10:27
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialPlanBo {

    @ApiModelProperty("分期号")
    @NotBlank
    private String stagePlanNo;

    @ApiModelProperty("当前分期数")
    @NotBlank
    private int stageNo;

    @ApiModelProperty("分期应还日期")
    @NotBlank
    private Date repaymentDate;

    @ApiModelProperty("本金")
    private int principal;

    @ApiModelProperty("剩余本金")
    private int leftPrincipal;

    @ApiModelProperty("利息")
    private int fee;

    @ApiModelProperty("剩余利息")
    private int leftFee;

    @ApiModelProperty("滞纳金")
    private int lateFee;

    @ApiModelProperty("剩余滞纳金")
    private int leftLateFee;

    @ApiModelProperty("罚息")
    private int interest;

    @ApiModelProperty("剩余罚息")
    private int leftInterest;

    @ApiModelProperty("提前结清手续费")
    private int earlySettleFee;

    @ApiModelProperty("剩余提前结清手续费")
    private int leftEarlySettleFee;

    @ApiModelProperty("保费")
    private int warrantyFee;

    @ApiModelProperty("剩余保费")
    private int leftWarrantyFee;

    @ApiModelProperty("本息+各类费用总和")
    private int amount;

    @ApiModelProperty("剩余本息+各类费用总和")
    private int leftAmount;

    @ApiModelProperty("本次还款金额")
    private int repayAmount;

    @ApiModelProperty("剩余金额是否变动：使用优惠券或者提前结清调减")
    private boolean leftAmountChanged;

    @ApiModelProperty("本次各个成分还款金额")
    private Map<ComponentsEnum, Integer> componentRepayValue;

    @ApiModelProperty("分期成分变动明细")
    private Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo;
}
