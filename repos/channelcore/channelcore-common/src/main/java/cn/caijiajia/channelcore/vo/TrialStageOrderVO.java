package cn.caijiajia.channelcore.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 试算订单信息
 */
@Getter
@Setter
public class TrialStageOrderVO {
    @ApiModelProperty("订单年化利率(通过核心接口获取最终定价)")
    @JsonProperty
    private BigDecimal interestRate;

    @ApiModelProperty("APR口径年化利率(名义年化)")
    @JsonProperty
    private BigDecimal aprIntRate;

    @ApiModelProperty("总期数")
    private Integer totalTerm;

    @ApiModelProperty("应还总金额")
    private Integer amount;

    @ApiModelProperty("应还本金")
    private Integer principle;

    @ApiModelProperty("应还利息")
    private Integer interest;

    @ApiModelProperty("应还保费")
    private Integer warrantyFee;

    @ApiModelProperty("总优惠金额")
    @JsonProperty
    private Integer totalCouponAmt;

    @ApiModelProperty("总调整金额")
    @JsonProperty
    private Integer totalAdjAmt;

    @ApiModelProperty("分期列表")
    private List<TrialStagePlanVO> trialStagePlanVOList;

    @ApiModelProperty("子订单试算结果")
    private List<TrialSubOrderVO> trialSubOrderVOList;
}
