package cn.caijiajia.repayengine.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "还款试算结果返回")
public class RepayTrialCalculationResp {

    @ApiModelProperty("总待还金额")
    private Integer totalAmount;

    @ApiModelProperty("本次总应还金额")
    private Integer repayAmount;

    @ApiModelProperty("原始总本金")
    private Integer originTotalPrincipal;

    @ApiModelProperty("原始总手续费")
    private Integer originTotalFee;

    @ApiModelProperty("原始总担保费")
    private Integer originTotalWarrantyFee;

    @ApiModelProperty("原始总滞纳金")
    private Integer originTotalLateFee;

    @ApiModelProperty("原始总罚息")
    private Integer originTotalInterest;

    @ApiModelProperty("原始总提前结清手续费")
    private Integer originTotalEarlySettleFee;

    @ApiModelProperty("实际应还总本金")
    private Integer totalPrincipal;

    @ApiModelProperty("实际应还总手续费")
    private Integer totalFee;

    @ApiModelProperty("实际应还总担保费")
    private Integer totalWarrantyFee;

    @ApiModelProperty("实际应还总滞纳金")
    private Integer totalLateFee;

    @ApiModelProperty("实际应还总罚息")
    private Integer totalInterest;

    @ApiModelProperty("实际应还总提前结清手续费")
    private Integer totalEarlySettleFee;

    @ApiModelProperty("减免总手续费")
    private Integer reduceTotalFee;

    @ApiModelProperty("减免总担保费")
    private Integer reduceTotalWarrantyFee;

    @ApiModelProperty("应还分期明细, 账单制不返回，分期制返回")
    private List<PlanRepayTrial> planRepayTrialList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanRepayTrial {

        @ApiModelProperty("期数")
        private Integer stageNo;

        @ApiModelProperty("分期总待还金额(即分期leftAmount)")
        private Integer totalAmount;

        @ApiModelProperty("本次应还总金额")
        private Integer amount;

        @ApiModelProperty("原始本金")
        private Integer originPrincipal;

        @ApiModelProperty("原始手续费")
        private Integer originFee;

        @ApiModelProperty("原始保费")
        private Integer originWarrantyFee;

        @ApiModelProperty("原始滞纳金")
        private Integer originLateFee;

        @ApiModelProperty("原始罚息")
        private Integer originInterest;

        @ApiModelProperty("原始提前结清手续费")
        private Integer originEarlySettleFee;

        @ApiModelProperty("应还本金")
        private Integer principal;

        @ApiModelProperty("应还手续费")
        private Integer fee;

        @ApiModelProperty("应还保费")
        private Integer warrantyFee;

        @ApiModelProperty("应还滞纳金")
        private Integer lateFee;

        @ApiModelProperty("应还罚息")
        private Integer interest;

        @ApiModelProperty("应还提前结清手续费")
        private Integer earlySettleFee;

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

        @ApiModelProperty("优惠券调减手续费")
        private int couponFeeDownAmount;

        @ApiModelProperty("提前结清调减手续费")
        private int earlySettleFeeDownAmount;

        @ApiModelProperty("优惠券调减担保费")
        private int couponWarrantyFeeDownAmount;

        @ApiModelProperty("提前结清调减担保费")
        private int earlySettleWarrantyFeeDownAmount;
    }

}
