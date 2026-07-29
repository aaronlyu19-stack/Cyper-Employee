package cn.caijiajia.lendengine.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: houjun
 * @Date: 2018/6/3 19:01
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanDom {
    /**
     * 还款金额=借款金额+利息
     */
    private Integer repayAmount;
    /**
     * 借款金额（本金）
     */
    private Integer lendAmount;
    /**
     * 费用
     */
    private Integer fee;
    /**
     * 还款日期
     */
    private Date repayDate;
    /**
     * 还款日期(字符串)
     */
    private String repayDateStr;

    /**
     * 优惠券减免的金额
     */
    private Integer preferential;

    /**
     * 保费
     */
    private int warrantyFee;

    @ApiModelProperty("资产管理咨询费")
    private Integer amcFee;

    @ApiModelProperty("原始资产管理咨询费")
    private Integer originalAmcFee;

    @ApiModelProperty("优惠券减免资产管理咨询费")
    private Integer couponAmcFee;

    @ApiModelProperty("需返现担资产管理咨询费")
    private Integer schdTotRebateAmcFee;

    @ApiModelProperty("调整减免资产管理咨询费")
    private Integer adjustAmcFee;

    @ApiModelProperty("降息金额")
    private Integer cutInterestAmount;

    @ApiModelProperty("服务费")
    private Integer merchantFee;

    @ApiModelProperty("优惠利息")
    private Integer couponFee;

    @ApiModelProperty("优惠保费")
    private Integer couponWarrantyFee;

    @ApiModelProperty("返现利息")
    private Integer schdTotRebateInterest;

    @ApiModelProperty("返现保费")
    private Integer schdTotRebateWarrantyFee;

    @ApiModelProperty("原始应还子担保费-切点以内")
    private Integer origSchdGuarFeeIn;
    @ApiModelProperty("应还子担保费-切点以内")
    private Integer schdTotalGuarFeeIn;
    @ApiModelProperty("优惠券减免子担保费-切点以内")
    private Integer coupGuarFeeIn;
    @ApiModelProperty("调减子担保费-切点以内")
    private Integer adjGuarFeeIn;

    @ApiModelProperty("原始应还子担保费-切点以外")
    private Integer origSchdGuarFeeOut;
    @ApiModelProperty("应还子担保费-切点以外")
    private Integer schdTotalGuarFeeOut;
    @ApiModelProperty("优惠券减免子担保费-切点以外")
    private Integer coupGuarFeeOut;
    @ApiModelProperty("调减子担保费-切点以外")
    private Integer adjGuarFeeOut;

    @ApiModelProperty("应还额外费用")
    private Integer extraFee;

    @ApiModelProperty("原始应还额外费用")
    private Integer originalExtraFee;

    @ApiModelProperty("优惠券减免额外费用")
    private Integer couponExtraFee;

}
