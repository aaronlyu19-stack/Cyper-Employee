package cn.caijiajia.accountingoperation.common.bo.manualdeduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @program: accountingoperation-parent
 * @description: 试算结果BO
 * @author: moruihai
 * @create: 2021-08-06 20:18
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrailPlanInfoBo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("分期")
    private String termNo;

    @ApiModelProperty("本金")
    private Integer leftPrincipal;

    @ApiModelProperty("本次入账后本金剩余应还金额")
    private Integer leftPrincipalAfterRepay;

    @ApiModelProperty("手续费")
    private Integer leftFee;

    @ApiModelProperty("担保费")
    private Integer leftWarrantyFee;

    @ApiModelProperty("提前结清手续费")
    private Integer leftEarlySettleFee;

    @ApiModelProperty("违约金")
    private Integer leftLateFee;

    @ApiModelProperty("罚息")
    private Integer leftPentyFee;

    @ApiModelProperty("复利")
    private Integer leftCompFee;

    @ApiModelProperty("资产管理咨询费")
    private Integer leftAmcFee;

    @ApiModelProperty("内部担保费")
    private Integer inLeftWarrantyFee;

    @ApiModelProperty("外部担保费")
    private Integer outLeftWarrantyFee;

    @ApiModelProperty("剩余还款金额")
    private Integer totalLeftAmount;

    @ApiModelProperty("试算还款金额")
    private Integer trailLeftAmount;
}
