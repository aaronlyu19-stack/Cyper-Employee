package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 10:26
 * @Description:
 */
@Data
@ApiModel(value = "还款计划")
public class RepayPlanBo {

    /**
     * 分期序号
     */
    @ApiModelProperty(value = "分期序号")
    private Integer stageIdx;
    /**
     * 还款金额
     */
    @ApiModelProperty(value = "还款金额")
    private Integer repayAmount;

    /**
     * 还款日
     */
    @ApiModelProperty(value = "还款日")
    private Date repayDate;
    /**
     * 借款金额
     * <p>为了规范化命名,已被 {@link #lendAmount}取代</p>
     *
     * @see #lendAmount
     */
    @Deprecated
    @ApiModelProperty(value = "借款金额，为了规范化命名,已被 {@link #lendAmount}取代")
    private Integer principle;
    /**
     * 借款金额
     */
    @ApiModelProperty(value = "借款金额")
    private Integer lendAmount;
    /**
     * 手续费
     */
    @ApiModelProperty(value = "手续费")
    private Integer fee;

    /**
     * 优惠券减免的金额
     */
    @ApiModelProperty(value = "优惠券减免的金额")
    private Integer preferential;

    /**
     * 保费
     */
    @ApiModelProperty(value = "保费")
    private Integer warrantyFee;

    @ApiModelProperty("降息金额")
    private Integer cutInterestAmount;

    @ApiModelProperty("服务费")
    private Integer merchantFee;

    @ApiModelProperty("优惠利息")
    private Integer couponFee;

    @ApiModelProperty("优惠保费")
    private Integer couponWarrantyFee;

    @Deprecated
    @ApiModelProperty("返现利息")
    private Integer schdTotRebateInterest;

    @Deprecated
    @ApiModelProperty("返现保费")
    private Integer schdTotRebateWarrantyFee;

    @ApiModelProperty("原始应还子担保费-切点以内")
    private Integer origSchdGuarFeeIn;
    @ApiModelProperty("应还子担保费-切点以内")
    private Integer schdTotalGuarFeeIn;
    @ApiModelProperty("优惠券减免子担保费-切点以内")
    private Integer coupGuarFeeIn;
    @Deprecated
    @ApiModelProperty("调减子担保费-切点以内")
    private Integer adjGuarFeeIn;

    @ApiModelProperty("原始应还子担保费-切点以外")
    private Integer origSchdGuarFeeOut;
    @ApiModelProperty("应还子担保费-切点以外")
    private Integer schdTotalGuarFeeOut;
    @ApiModelProperty("优惠券减免子担保费-切点以外")
    private Integer coupGuarFeeOut;
    @Deprecated
    @ApiModelProperty("调减子担保费-切点以外")
    private Integer adjGuarFeeOut;

    @ApiModelProperty("资产管理咨询费")
    private Integer amcFee;

    @ApiModelProperty("原始资产管理咨询费")
    private Integer originalAmcFee;

    @ApiModelProperty("优惠券减免资产管理咨询费")
    private Integer couponAmcFee;

    @Deprecated
    @ApiModelProperty("需返现担资产管理咨询费")
    private Integer schdTotRebateAmcFee;

    @Deprecated
    @ApiModelProperty("调整减免资产管理咨询费")
    private Integer adjustAmcFee;

    @ApiModelProperty("应还额外费用")
    private Integer extraFee;

    @ApiModelProperty("原始应还额外费用")
    private Integer originalExtraFee;

    @ApiModelProperty("优惠券减免额外费用")
    private Integer couponExtraFee;


}
