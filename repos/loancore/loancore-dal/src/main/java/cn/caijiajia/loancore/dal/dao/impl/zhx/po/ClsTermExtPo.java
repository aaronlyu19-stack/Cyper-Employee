package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * Title: 期供扩展表
 * Description: 期供扩展表
 * Copyright: 数禾科技 Copyright(c) 2025-03-25
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_term_ext")
public class ClsTermExtPo extends BasePo {
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 借据期供编号
     */
    private String termId;
    /**
     * 原始返现总金额
     */
    private Integer originRebateAmt;
    /**
     * 原始返现本金
     */
    private Integer originRebatePrin;
    /**
     * 原始返现利息
     */
    private Integer originRebateInt;
    /**
     * 原始返现担保费
     */
    private Integer originRebateGuarFee;
    /**
     * 原始返现提前结清手续费
     */
    private Integer originRebatePreFee;
    /**
     * 应返现总金额
     */
    private Integer schdTotalRebateAmt;
    /**
     * 应返现本金
     */
    private Integer schdTotalRebatePrin;
    /**
     * 应返现利息
     */
    private Integer schdTotalRebateInt;
    /**
     * 应返现担保费
     */
    private Integer schdTotalRebateGuarFee;
    /**
     * 返现提前结清手续费
     */
    private Integer schdTotalRebatePreFee;
    /**
     * 已返现总金额
     */
    private Integer rebatedAmt;
    /**
     * 已返现本金
     */
    private Integer rebatedPrin;
    /**
     * 已返现利息
     */
    private Integer rebatedInt;
    /**
     * 已返现担保费
     */
    private Integer rebatedGuarFee;
    /**
     * 已返提前结清手续费
     */
    private Integer rebatedPreFee;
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
    /**
     * 工单调账金额
     */
    private Integer adjustChangeAmt;
    /**
     * 已还担保费-切点以内
     */
    private Integer paidGuaranteeFeeIn;
    /**
     * 已还担保费-切点以外
     */
    private Integer paidGuaranteeFeeOut;
    /**
     * 未还担保费-切点以内
     */
    private Integer unpaidGuarFeeIn;
    /**
     * 未还担保费-切点以外
     */
    private Integer unpaidGuarFeeOut;
}
