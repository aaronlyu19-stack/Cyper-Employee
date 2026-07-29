package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * Title: 分期扩展变更记录表
 * Description: 分期扩展变更记录表
 * Copyright: 数禾科技 Copyright(c) 2025-03-25
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_term_ext_log")
public class ClsTermExtLogPo extends BasePo {
    /**
     * 业务主键全局唯一
     */
    private String termLogId;
    /**
     * 用户id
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
     * 调整类型
     */
    private String adjustType;
    /**
     * 调整ID
     */
    private String adjustId;
    /**
     * 关联ID
     */
    private String logUnionId;
    /**
     * 原始应还担保费-切点以内
     */
    private Integer origSchdGuarFeeIn;
    /**
     * 原始应还担保费-切点以外
     */
    private Integer origSchdGuarFeeOut;
    /**
     * 应还担保费-切点以内-前值
     */
    private Integer preSchdTotalGuarFeeIn;
    /**
     * 应还担保费-切点以内-后值
     */
    private Integer postSchdTotalGuarFeeIn;
    /**
     * 应还担保费-切点以外-前值
     */
    private Integer preSchdTotalGuarFeeOut;
    /**
     * 应还担保费-切点以外-后值
     */
    private Integer postSchdTotalGuarFeeOut;
    /**
     * 优惠担保费-切点以内-前值
     */
    private Integer preCoupGuarFeeIn;
    /**
     * 优惠担保费-切点以内-后值
     */
    private Integer postCoupGuarFeeIn;
    /**
     * 优惠担保费-切点以外-前值
     */
    private Integer preCoupGuarFeeOut;
    /**
     * 优惠担保费-切点以外-后值
     */
    private Integer postCoupGuarFeeOut;
    /**
     * 调整担保费-切点以内-前值
     */
    private Integer preAdjGuarFeeIn;
    /**
     * 调整担保费-切点以内-后值
     */
    private Integer postAdjGuarFeeIn;
    /**
     * 调整担保费-切点以外-前值
     */
    private Integer preAdjGuarFeeOut;
    /**
     * 调整担保费-切点以外-后值
     */
    private Integer postAdjGuarFeeOut;
    /**
     * 已还担保费-切点以内-前值
     */
    private Integer prePaidGuarFeeIn;
    /**
     * 已还担保费-切点以内-后值
     */
    private Integer postPaidGuarFeeIn;
    /**
     * 已还担保费-切点以外-前值
     */
    private Integer prePaidGuarFeeOut;
    /**
     * 已还担保费-切点以外-后值
     */
    private Integer postPaidGuarFeeOut;
    /**
     * 未还担保费-切点以内-前值
     */
    private Integer preUnpaidGuarFeeIn;
    /**
     * 未还担保费-切点以内-后值
     */
    private Integer postUnpaidGuarFeeIn;
    /**
     * 未还担保费-切点以外-前值
     */
    private Integer preUnpaidGuarFeeOut;
    /**
     * 未还担保费-切点以外-后值
     */
    private Integer postUnpaidGuarFeeOut;
    /**
     * 应返总金额前值
     */
    private Integer preSchdTotalRebateAmt;
    /**
     * 应返总金额后值
     */
    private Integer postSchdTotalRebateAmt;
    /**
     * 已返总金额前值
     */
    private Integer preRebatedAmt;
    /**
     * 已返总金额后值
     */
    private Integer postRebatedAmt;
    /**
     * 应返本金前值
     */
    private Integer preSchdTotalRebatePrin;
    /**
     * 应返本金后值
     */
    private Integer postSchdTotalRebatePrin;
    /**
     * 已返本金前值
     */
    private Integer preRebatedPrin;
    /**
     * 已返本金后值
     */
    private Integer postRebatedPrin;
    /**
     * 应返利息前值
     */
    private Integer preSchdTotalRebateInt;
    /**
     * 应返利息后值
     */
    private Integer postSchdTotalRebateInt;
    /**
     * 已返利息前值
     */
    private Integer preRebatedInt;
    /**
     * 已返利息后值
     */
    private Integer postRebatedInt;
    /**
     * 应返担保费前值
     */
    private Integer preSchdTotalRebateGuarFee;
    /**
     * 应返担保费后值
     */
    private Integer postSchdTotalRebateGuarFee;
    /**
     * 已返担保费前值
     */
    private Integer preRebatedGuarFee;
    /**
     * 已返担保费后值
     */
    private Integer postRebatedGuarFee;
    /**
     * 应返提前结清手续费前值
     */
    private Integer preSchdTotalRebatePreFee;
    /**
     * 应返提前结清手续费后值
     */
    private Integer postSchdTotalRebatePreFee;
    /**
     * 已返提前结清手续费前值
     */
    private Integer preRebatedPreFee;
    /**
     * 已返提前结清手续费后值
     */
    private Integer postRebatedPreFee;
}
