package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * @author zhangxin
 * @date 2019-09-20 13:42
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RepayStagePlanBo {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("手续费")
    private Integer fee;

    @ApiModelProperty("罚息")
    private Integer interest;

    @ApiModelProperty("滞纳金")
    private Integer lateFee;

    @ApiModelProperty("本金")
    private Integer principal;

    @ApiModelProperty("实际还款日期")
    private Date repaidAt;

    @ApiModelProperty("应还款日")
    private Date repaymentDate;

    @ApiModelProperty("分期总金额")
    private Integer amount;

    @ApiModelProperty("分期序号")
    private Integer stageNo;

    @ApiModelProperty("剩余本金")
    private Integer leftPrincipal;

    @ApiModelProperty("剩余手续费")
    private Integer leftFee;

    @ApiModelProperty("剩余罚息")
    private Integer leftInterest;

    @ApiModelProperty("剩余滞纳金")
    private Integer leftLateFee;

    @ApiModelProperty("剩余总金额")
    private Integer leftAmount;

    @ApiModelProperty("提前结清手续费")
    private Integer prepaymentFee;

    @ApiModelProperty("剩余提前结清手续费")
    private Integer leftPrepaymentFee;

    @ApiModelProperty("保费")
    private Integer warrantyFee;

    @ApiModelProperty("剩余保费")
    private Integer leftWarrantyFee;

    @ApiModelProperty("复利")
    private Integer compoundInterest;

    @ApiModelProperty("剩余复利")
    private Integer leftCompoundInterest;

    @ApiModelProperty("资产管理咨询费")
    private Integer amcFee;

    @ApiModelProperty("剩余资产管理咨询费")
    private Integer leftAmcFee;


}
