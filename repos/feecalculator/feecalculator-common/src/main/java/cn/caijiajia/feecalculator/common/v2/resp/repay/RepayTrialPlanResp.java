package cn.caijiajia.feecalculator.common.v2.resp.repay;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author yinjiaqi
 * @Date 2019/8/29 22:36
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialPlanResp {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("分期逾期状态")
    private String exceedStatus;

    @ApiModelProperty("分期总待还金额(即分期leftAmount)")
    private Integer totalAmount;

    @ApiModelProperty("本次应还总金额")
    private Integer amount;

    @ApiModelProperty("应还本金")
    private Integer principal;

    @ApiModelProperty("应还利息/服务费")
    private Integer fee;

    @ApiModelProperty("应还保费")
    private Integer warrantyFee;

    @ApiModelProperty("应还滞纳金")
    private Integer lateFee;

    @ApiModelProperty("应还罚息")
    private Integer interest;

    @ApiModelProperty("应还提前结清手续费")
    private Integer earlySettleFee;

    @ApiModelProperty("提前结清手续费计费本金")
    private Integer calcEarlySettlePrincipal;

    @ApiModelProperty("应还服务费")
    private Integer merchantFee;

    @ApiModelProperty("提前结清减免金额")
    private Integer reduceAmount;

    @ApiModelProperty("优惠券减免金额")
    private Integer couponReduceAmount;

    @ApiModelProperty("分期成分变动明细")
    private Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo;

}
