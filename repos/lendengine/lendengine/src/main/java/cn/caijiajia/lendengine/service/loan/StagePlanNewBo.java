package cn.caijiajia.lendengine.service.loan;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @program loan
 * @description:
 * @author: moruihai
 * @create: 2020/05/26 16:05
 */
@Data
public class StagePlanNewBo {

    private String stagePlanNo;

    private String orderNo;

    private String uid;

    private Integer stageTotal;

    private String status;

    private String exceedStatus;


    private Integer principal;

    //原始本金
    private Integer originalPrincipal;

    //优惠券减免本金
    private Integer couponPrincipal;

    //调整减免本金
    private Integer adjustPrincipal;

    //实际利息
    private Integer interest;

    //原始利息
    private Integer originalInterest;

    //优惠券减免利息
    private Integer couponInterest;

    //调整减免利息
    private Integer adjustInterest;

    //保费
    private Integer warrantyFee;

    //原始保费
    private Integer originalWarrantyFee;

    //优惠券减免保费
    private Integer couponWarrantyFee;

    //调整减免本金
    private Integer adjustWarrantyFee;

    //总应还金额
    private Integer totalAmount;

    //原始总应还金额
    private Integer originalTotalAmount;

    //期数
    private Integer stageNo;

    //分期应还款日
    private Date repaymentDate;

    //需返现本金
    private Integer schdTotRebatePrincipal;

    //需返现利息
    private Integer schdTotRebateInterest;

    //需返现担保费
    private Integer schdTotRebateWarrantyFee;

    /**
     * 原始应还担保费-切点以内
     */
    private Integer origSchdGuarFeeIn;
    /**
     * 原始应还担保费-切点以外
     */
    private Integer origSchdGuarFeeOut;
    /**
     * 应还担保费-切点以内
     */
    private Integer schdTotalGuarFeeIn;
    /**
     * 应还担保费-切点以外
     */
    private Integer schdTotalGuarFeeOut;
    /**
     * 优惠担保费-切点以内
     */
    private Integer coupGuarFeeIn;
    /**
     * 优惠担保费-切点以外
     */
    private Integer coupGuarFeeOut;
    /**
     * 调整担保费-切点以内
     */
    private Integer adjGuarFeeIn;
    /**
     * 调整担保费-切点以外
     */
    private Integer adjGuarFeeOut;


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

    @ApiModelProperty("总AMC费用")
    private Integer totalAmcFee;


}
