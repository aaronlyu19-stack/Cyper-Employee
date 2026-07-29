package cn.caijiajia.feecalculator.common.v3.resp;

import cn.caijiajia.feecalculator.common.v2.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author yinjiaqi
 * @Date 2019/8/30 18:13
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentPlanInfo {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("期数")
    private Integer stageNo;

//    @ApiModelProperty("分期总应还金额")
//    private Integer amount;
//
//    @ApiModelProperty("分期剩余应还金额")
//    private Integer leftAmount;
//
//    @ApiModelProperty("本次还款入账金额")
//    private Integer repayAmount;

    @ApiModelProperty("分期成分变动明细")
    private Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo;

}
