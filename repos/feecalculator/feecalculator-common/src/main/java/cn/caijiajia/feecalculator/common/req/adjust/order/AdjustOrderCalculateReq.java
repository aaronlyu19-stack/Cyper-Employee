package cn.caijiajia.feecalculator.common.req.adjust.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-07-16 14:36
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdjustOrderCalculateReq {

    @NotNull
    @ApiModelProperty("订单号")
    private String orderNo;

    @NotNull
    @Valid
    @ApiModelProperty("可调账的分期信息")
    private List<PlanInfo> planInfos;

    @NotNull
    @Valid
    @ApiModelProperty("调账成分明细")
    private List<AdjustComponentDetail> componentDetails;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanInfo{

        @NotNull
        @ApiModelProperty("分期号")
        private String stagePlanNo;

        @NotNull
        @ApiModelProperty("剩余手续费")
        private Integer fee;

        @NotNull
        @ApiModelProperty("剩余罚息")
        private Integer interest;

        @NotNull
        @ApiModelProperty("剩余滞纳金")
        private Integer lateFee;

        @NotNull
        @ApiModelProperty("剩余保费")
        private Integer warrantyFee;

        @ApiModelProperty("剩余提前结清手续费")
        private Integer earlySettleFee;

        @NotNull
        @ApiModelProperty("累计调减手续费")
        private Integer adjustDownTotalFee;

        @NotNull
        @ApiModelProperty("累计调减罚息")
        private Integer adjustDownTotalInterest;

        @NotNull
        @ApiModelProperty("累计调减滞纳金")
        private Integer adjustDownTotalLateFee;

        @NotNull
        @ApiModelProperty("累计调减保费")
        private Integer adjustDownTotalWarrantyFee;

        @ApiModelProperty("累计调减提前结清手续费")
        private Integer adjustDownTotalEarlySettleFee;
    }


}
