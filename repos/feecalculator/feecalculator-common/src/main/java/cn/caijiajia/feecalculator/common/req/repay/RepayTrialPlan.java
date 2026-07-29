package cn.caijiajia.feecalculator.common.req.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2019/8/29 21:59
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialPlan {

    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    private String stagePlanNo;

    @ApiModelProperty("当前分期数")
    @NotNull(message = "当前分期数不能为空")
    private Integer stageNo;

    @ApiModelProperty("分期应还日期")
    @NotNull(message = "分期应还日期不能为空")
    private Date repaymentDate;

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

    @ApiModelProperty("复利")
    private Integer compoundInterest;

    @ApiModelProperty("剩余复利")
    private Integer leftCompoundInterest;

    @ApiModelProperty("本息+各类费用总和")
    private Integer amount;

    @ApiModelProperty("剩余本息+各类费用总和")
    private Integer leftAmount;


}
