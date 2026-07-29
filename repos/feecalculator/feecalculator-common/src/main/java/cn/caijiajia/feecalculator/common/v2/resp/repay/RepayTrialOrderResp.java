package cn.caijiajia.feecalculator.common.v2.resp.repay;

import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author yinjiaqi
 * @Date 2019/8/29 22:35
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialOrderResp {

    @ApiModelProperty("订单号")
    private String stageOrderNo;

    @ApiModelProperty("账期")
    private String billCycle;

    @ApiModelProperty("待还总金额")
    private Integer totalAmount;

    @ApiModelProperty("实际应还总金额")
    private Integer repayAmount;

    @ApiModelProperty("应还总本金")
    private Integer repayPrincipal;

    @ApiModelProperty("应还总利息")
    private Integer repayFee;

    @ApiModelProperty("应还总保费")
    private Integer repayWarrantyFee;

    @ApiModelProperty("应还提前结清手续费")
    private Integer repayEarlySettleFee;

    @ApiModelProperty("还款金额计算规则")
    private RepayTrialConfigsV2 repayTrialConfig;

    @ApiModelProperty("是否是提前结清")
    private Boolean isEarlySettle;

    @ApiModelProperty("应还分期明细")
    private List<RepayTrialPlanResp> repayTrialPlanRespList;

    @ApiModelProperty("资方提前结清收取金额")
    private Map<ComponentsEnum, Integer> bankAdjustedComponents;

    @ApiModelProperty("本次还款分期是否全部结清")
    private Boolean isAllPlanPayOff;

    @ApiModelProperty("优惠券减免金额")
    private Integer couponReduceAmount;

    @ApiModelProperty("溢缴款抵扣金额")
    private Integer overRepayAmount;

    @ApiModelProperty("银行卡需支付金额")
    private Integer cardRepayAmount;

    @ApiModelProperty("退款金额")
    private Integer refundAmount = 0;

}
