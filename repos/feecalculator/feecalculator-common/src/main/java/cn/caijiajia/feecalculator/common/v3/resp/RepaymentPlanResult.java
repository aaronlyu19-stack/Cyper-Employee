package cn.caijiajia.feecalculator.common.v3.resp;

import cn.caijiajia.feecalculator.common.constant.PlanStatusEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-11-30 10:31
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class RepaymentPlanResult {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("账期")
    private String stmtNo;

    @ApiModelProperty("试算后分期总应还金额")
    private Integer amount;

    @ApiModelProperty("试算后分期剩余应还金额")
    private Integer leftAmount;

    @ApiModelProperty("本次还款入账金额")
    private Integer repayAmount;

    /**
     * 分期还款方式
     * @see cn.caijiajia.feecalculator.common.constant.RepaySceneEnum
     */
    @ApiModelProperty("分期还款方式")
    private String repayScene;

    /**cn.sunline.feignclient.model.tfc
     * @see  cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum
     */
    @ApiModelProperty("本次还款订单回灌类型")
    private String rechargeType;

    @ApiModelProperty("试算后分期状态")
    private PlanStatusEnum planStatus;

    @ApiModelProperty("应还款日期")
    private Date pmtDueDate;

    @ApiModelProperty("分期成分变动明细")
    private Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo;

    @ApiModelProperty("分期子成分变动明细")
    private Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBo;

}
