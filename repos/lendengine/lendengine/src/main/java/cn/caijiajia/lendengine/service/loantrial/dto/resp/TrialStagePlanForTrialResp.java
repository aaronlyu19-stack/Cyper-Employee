package cn.caijiajia.lendengine.service.loantrial.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yinjiaqi
 * @Date 2020/5/9 11:54
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TrialStagePlanForTrialResp {

    @ApiModelProperty("本金")
    private Integer principal;

    @ApiModelProperty("原始本金")
    private Integer originalPrincipal;

    @ApiModelProperty("优惠券减免本金")
    private Integer couponPrincipal;

    @ApiModelProperty("需返现本金")
    private Integer schdTotRebatePrincipal;

    @ApiModelProperty("调整减免本金")
    private Integer adjustPrincipal;

    @ApiModelProperty("实际利息")
    private Integer interest;

    @ApiModelProperty("原始利息")
    private Integer originalInterest;

    @ApiModelProperty("优惠券减免利息")
    private Integer couponInterest;

    @ApiModelProperty("需返现利息")
    private Integer schdTotRebateInterest;

    @ApiModelProperty("调整减免利息")
    private Integer adjustInterest;

    @ApiModelProperty("保费")
    private Integer warrantyFee;

    @ApiModelProperty("原始保费")
    private Integer originalWarrantyFee;

    @ApiModelProperty("优惠券减免保费")
    private Integer couponWarrantyFee;

    @ApiModelProperty("需返现担保费")
    private Integer schdTotRebateWarrantyFee;

    @ApiModelProperty("调整减免保费")
    private Integer adjustWarrantyFee;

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

    @ApiModelProperty("总应还金额")
    private Integer totalAmount;

    @ApiModelProperty("原始总应还金额")
    private Integer originalTotalAmount;

    @ApiModelProperty("期数")
    private Integer stageNo;

    @ApiModelProperty("分期应还款日")
    private Date repaymentDate;

    @ApiModelProperty("降息金额")
    private Integer cutInterestRates;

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
    @Deprecated
    private Integer adjGuarFeeOut;

    @ApiModelProperty("应还额外费用")
    private Integer extraFee;

    @ApiModelProperty("原始应还额外费用")
    private Integer originalExtraFee;

    @ApiModelProperty("优惠券减免额外费用")
    private Integer couponExtraFee;
}
