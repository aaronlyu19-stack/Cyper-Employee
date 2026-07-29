package cn.caijiajia.repayengine.common.api.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 还款试算结果返回
 * @description: 还款试算结果返回
 * @author: wuqingwu
 * @create: 2024/09/09 10:30
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款试算结果返回")
public class RepayTrialApiResp {

    /**
     * 用户标识
     */
    @ApiModelProperty("用户标识")
    private String uid;
    /**
     * 试算后应还金额
     */
    @ApiModelProperty("试算后应还金额")
    private Integer repayAmount;
    /**
     * 订单明细
     */
    @ApiModelProperty("订单明细")
    private List<TrialOrder> trialOrderList;





    /**
     * 订单明细
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("订单详情列表")
    public static class TrialOrder {
        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("本次订单应还总金额")
        private Integer orderRepayAmount;

        @ApiModelProperty("总应还本金")
        private Integer scheduledPrincipal;
        @ApiModelProperty("总应还利息")
        private Integer scheduledInterest;
        @ApiModelProperty("总应还担保费")
        private Integer scheduledGuaranteeFee;
        @ApiModelProperty("总应还罚息")
        private Integer scheduledPen;
        @ApiModelProperty("总应还滞纳金")
        private Integer scheduledLateFee;
        @ApiModelProperty("总应还提前结清手续费")
        private Integer scheduledPreFee;
        @ApiModelProperty("总应还复利")
        private Integer scheduledCompFee;


        @ApiModelProperty("本次还款本金")
        private Integer repayPrincipal;
        @ApiModelProperty("本次还款利息")
        private Integer repayInterest;
        @ApiModelProperty("本次还款担保费")
        private Integer repayGuaranteeFee;
        @ApiModelProperty("本次还款罚息")
        private Integer repayPen;
        @ApiModelProperty("本次还款提前结清手续费")
        private Integer repayPreFee;
        @ApiModelProperty("本次还款滞纳金")
        private Integer repayLateFee;
        @ApiModelProperty("本次还款复利")
        private Integer repayCompFee;

        @ApiModelProperty("分期明细")
        private List<TrialPlan> trialPlanList;

        @ApiModelProperty("分期明细")
        private List<SubOrder> subOrderList;
    }

    /**
     * 子订单详情
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("子订单详情")
    public static class SubOrder {
        @ApiModelProperty("子订单号")
        private String subOrderNo;
        @ApiModelProperty("本次子订单应还总金额")
        private Integer orderRepayAmount;
        @ApiModelProperty("子订单放款方")
        private String subAssetId;
        @ApiModelProperty("本次还款本金")
        private Integer repayPrincipal;
        @ApiModelProperty("本次还款利息")
        private Integer repayInterest;
        @ApiModelProperty("本次还款担保费")
        private Integer repayGuaranteeFee;
        @ApiModelProperty("本次还款罚息")
        private Integer repayPen;
        @ApiModelProperty("本次还款提前结清手续费")
        private Integer repayPreFee;
        @ApiModelProperty("本次还款滞纳金")
        private Integer repayLateFee;
        @ApiModelProperty("本次还款复利")
        private Integer repayCompFee;

    }
    /**
     * 分期明细
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("订单详情列表")
    public static class TrialPlan {
        @ApiModelProperty("分期号")
        private String planNo;
        @ApiModelProperty("本次分期应还总金额")
        private Integer planRepayAmount;
        @ApiModelProperty("期数")
        private Integer stageNo;

        @ApiModelProperty("本次还款本金")
        private Integer repayPrincipal;
        @ApiModelProperty("本次还款利息")
        private Integer repayInterest;
        @ApiModelProperty("本次还款担保费")
        private Integer repayGuaranteeFee;
        @ApiModelProperty("本次还款罚息")
        private Integer repayPen;
        @ApiModelProperty("本次还款提前结清手续费")
        private Integer repayPreFee;
        @ApiModelProperty("本次还款滞纳金")
        private Integer repayLateFee;
        @ApiModelProperty("本次还款复利")
        private Integer repayCompFee;

        @ApiModelProperty("总应还本金")
        private Integer scheduledPrincipal;
        @ApiModelProperty("总应还利息")
        private Integer scheduledInterest;
        @ApiModelProperty("总应还担保费")
        private Integer scheduledGuaranteeFee;
        @ApiModelProperty("总应还罚息")
        private Integer scheduledPen;
        @ApiModelProperty("总应还滞纳金")
        private Integer scheduledLateFee;
        @ApiModelProperty("总应还提前结清手续费")
        private Integer scheduledPreFee;
        @ApiModelProperty("总应还复利")
        private Integer scheduledCompFee;
    }
}
