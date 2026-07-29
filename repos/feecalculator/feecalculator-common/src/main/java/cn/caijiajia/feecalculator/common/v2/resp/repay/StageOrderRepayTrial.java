package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-05-07 10:36
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderRepayTrial {

    @ApiModelProperty("待还总金额")
    private Integer totalAmount;

    @ApiModelProperty("应还总金额")
    private Integer repayAmount;

    @ApiModelProperty("应还分期明细")
    private List<PlanRepayTrial> planRepayTrialList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanRepayTrial {

        @ApiModelProperty("用户id")
        private String uid;

        @ApiModelProperty("订单号")
        private String stageOrderNo;

        @ApiModelProperty("资金方")
        private String bank;

        @ApiModelProperty("分期号")
        private String stagePlanNo;

        @ApiModelProperty("期数")
        private Integer stageNo;

        @ApiModelProperty("分期当前状态")
        private String status;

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

        @ApiModelProperty("分期调减信息")
        private PlanAdjustInfoBo planAdjustInfoBo;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanAdjustInfoBo {

        @ApiModelProperty("分期号")
        private String stagePlanNo;

        @ApiModelProperty("减免手续费")
        private int reduceFee;

        @ApiModelProperty("手续费是否调减")
        private Boolean feeDown;

        @ApiModelProperty("工单调减手续费")
        private int workOrderFeeDownAmount;

        @ApiModelProperty("提前结清调减手续费")
        private int earlySettleFeeDownAmount;

        @ApiModelProperty("担保费是否调减")
        private Boolean warrantyFeeDown;

        @ApiModelProperty("工单调减担保费")
        private int workOrderWarrantyFeeDownAmount;

        @ApiModelProperty("优惠券调减担保费")
        private int couponWarrantyFeeDownAmount;

        @ApiModelProperty("提前结清调减担保费")
        private int earlySettleWarrantyFeeDownAmount;
    }

}
