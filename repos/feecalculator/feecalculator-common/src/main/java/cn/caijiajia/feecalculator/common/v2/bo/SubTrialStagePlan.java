package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 分期子成分
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SubTrialStagePlan {

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("原始应还子担保费-切点以内")
    private Integer origSchdGuarFeeIn;
    @ApiModelProperty("应还子担保费-切点以内")
    private Integer schdTotalGuarFeeIn;
    @ApiModelProperty("优惠券减免子担保费-切点以内")
    private Integer coupGuarFeeIn;
    @ApiModelProperty("优惠券返现子担保费-切点以内")
    private Integer rebateGuarFeeIn;
    @ApiModelProperty("调减子担保费-切点以内")
    private Integer adjGuarFeeIn;
    
    @ApiModelProperty("原始应还子担保费-切点以外")
    private Integer origSchdGuarFeeOut;
    @ApiModelProperty("应还子担保费-切点以外")
    private Integer schdTotalGuarFeeOut;
    @ApiModelProperty("优惠券减免子担保费-切点以外")
    private Integer coupGuarFeeOut;
    @ApiModelProperty("优惠券返现子担保费-切点以外")
    private Integer rebateGuarFeeOut;
    @ApiModelProperty("调减子担保费-切点以外")
    private Integer adjGuarFeeOut;
}
