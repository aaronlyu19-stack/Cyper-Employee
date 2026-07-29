package cn.sunline.cls.base.facility.infrastructure.shared.model;


import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import cn.sunline.common.annotation.LogicalName;

/**
 * @author kite-maven-plugin
 * 分期扩展表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("分期扩展表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_term_ext")
public class ClsTermExtWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("客户唯一标识")
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;

    @LogicalName("借据编号")
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;

    @LogicalName("借据期供编号")
    @Column(name = "term_id", nullable = false, length = 50)
    private String termId;

    @LogicalName("应返现总金额")
    @Column(name = "schd_total_rebate_amt", nullable = true)
    private Integer schdTotalRebateAmt;

    @LogicalName("应返现本金")
    @Column(name = "schd_total_rebate_prin", nullable = true)
    private Integer schdTotalRebatePrin;

    @LogicalName("应返现利息")
    @Column(name = "schd_total_rebate_int", nullable = true)
    private Integer schdTotalRebateInt;

    @LogicalName("应返现担保费")
    @Column(name = "schd_total_rebate_guar_fee", nullable = true)
    private Integer schdTotalRebateGuarFee;

    @LogicalName("已返现总金额")
    @Column(name = "rebated_amt", nullable = true)
    private Integer rebatedAmt;

    @LogicalName("已返现本金")
    @Column(name = "rebated_prin", nullable = true)
    private Integer rebatedPrin;

    @LogicalName("已返现利息")
    @Column(name = "rebated_int", nullable = true)
    private Integer rebatedInt;

    @LogicalName("已返现担保费")
    @Column(name = "rebated_guar_fee", nullable = true)
    private Integer rebatedGuarFee;

    @LogicalName("创建人")
    @Column(name = "created_by", nullable = false, length = 32)
    private String createdBy;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("创建时间")
    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("最后更新时间")
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;

    @LogicalName("更新人")
    @Column(name = "updated_by", nullable = false, length = 32)
    private String updatedBy;

    @LogicalName("返现提前结清手续费")
    @Column(name = "schd_total_rebate_pre_fee", nullable = true)
    private Integer schdTotalRebatePreFee;

    @LogicalName("已返提前结清手续费")
    @Column(name = "rebated_pre_fee", nullable = true)
    private Integer rebatedPreFee;

    @LogicalName("原始应还保费-24以内")
    @Column(name = "orig_schd_guar_fee_in", nullable = true)
    private Integer origSchdGuarFeeIn;

    @LogicalName("原始应还保费-24以外")
    @Column(name = "orig_schd_guar_fee_out", nullable = true)
    private Integer origSchdGuarFeeOut;

    @LogicalName("应还总保费-24以内")
    @Column(name = "schd_guarantee_fee_in", nullable = true)
    private Integer schdGuaranteeFeeIn;

    @LogicalName("应还总保费-24以外")
    @Column(name = "schd_guarantee_fee_out", nullable = true)
    private Integer schdGuaranteeFeeOut;

    @LogicalName("应还担保费-24以内")
    @Column(name = "schd_total_guar_fee_in", nullable = true)
    private Integer schdTotalGuarFeeIn;

    @LogicalName("应还担保费-24以外")
    @Column(name = "schd_total_guar_fee_out", nullable = true)
    private Integer schdTotalGuarFeeOut;

    @LogicalName("优惠保费-24以内")
    @Column(name = "coup_guar_fee_in", nullable = true)
    private Integer coupGuarFeeIn;

    @LogicalName("优惠保费-24以外")
    @Column(name = "coup_guar_fee_out", nullable = true)
    private Integer coupGuarFeeOut;

    @LogicalName("调整保费-24以内")
    @Column(name = "adj_guar_fee_in", nullable = true)
    private Integer adjGuarFeeIn;

    @LogicalName("调整保费-24以外")
    @Column(name = "adj_guar_fee_out", nullable = true)
    private Integer adjGuarFeeOut;

    @LogicalName("已还担保费-24以内")
    @Column(name = "paid_guarantee_fee_in", nullable = true)
    private Integer paidGuaranteeFeeIn;

    @LogicalName("已还担保费-24以外")
    @Column(name = "paid_guarantee_fee_out", nullable = true)
    private Integer paidGuaranteeFeeOut;

    @LogicalName("未还担保费-24以内")
    @Column(name = "unpaid_guar_fee_in", nullable = true)
    private Integer unpaidGuarFeeIn;

    @LogicalName("未还担保费-24以外")
    @Column(name = "unpaid_guar_fee_out", nullable = true)
    private Integer unpaidGuarFeeOut;

    @LogicalName("工单调账金额")
    @Column(name = "adjust_change_amt", nullable = true)
    private Integer adjustChangeAmt;

    @LogicalName("原始返现总金额")
    @Column(name = "origin_rebate_amt", nullable = true)
    private Integer originRebateAmt;

    @LogicalName("原始返现本金")
    @Column(name = "origin_rebate_prin", nullable = true)
    private Integer originRebatePrin;

    @LogicalName("原始返现利息")
    @Column(name = "origin_rebate_int", nullable = true)
    private Integer originRebateInt;

    @LogicalName("原始返现担保费")
    @Column(name = "origin_rebate_guar_fee", nullable = true)
    private Integer originRebateGuarFee;

    @LogicalName("原始返现提前结清手续费")
    @Column(name = "origin_rebate_pre_fee", nullable = true)
    private Integer originRebatePreFee;

    @LogicalName("原始返现资产管理咨询费")
    @Column(name="origin_rebate_amc_fee", nullable=true)
    private Integer originRebateAmcFee;

    @LogicalName("应返现资产管理咨询费")
    @Column(name="schd_total_rebate_amc_fee", nullable=true)
    private Integer schdTotalRebateAmcFee;

    @LogicalName("已返资产管理咨询费")
    @Column(name="rebated_amc_fee", nullable=true)
    private Integer rebatedAmcFee;

    /**
     * <p>ID</p>
     */
    public Long getId() {
        return id;
    }

    /**
     * <p>ID</p>
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * <p>客户唯一标识</p>
     * <p>客户唯一标识</p>
     */
    public String getUid() {
        return uid;
    }

    /**
     * <p>客户唯一标识</p>
     * <p>客户唯一标识</p>
     */
    public void setUid(String uid) {
        this.uid = uid;
    }

    /**
     * <p>借据编号</p>
     * <p>借据编号</p>
     */
    public String getBillNo() {
        return billNo;
    }

    /**
     * <p>借据编号</p>
     * <p>借据编号</p>
     */
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    /**
     * <p>借据期供编号</p>
     * <p>借据期供编号</p>
     */
    public String getTermId() {
        return termId;
    }

    /**
     * <p>借据期供编号</p>
     * <p>借据期供编号</p>
     */
    public void setTermId(String termId) {
        this.termId = termId;
    }

    /**
     * <p>应返现总金额</p>
     * <p>应返现总金额</p>
     */
    public Integer getSchdTotalRebateAmt() {
        return schdTotalRebateAmt;
    }

    /**
     * <p>应返现总金额</p>
     * <p>应返现总金额</p>
     */
    public void setSchdTotalRebateAmt(Integer schdTotalRebateAmt) {
        this.schdTotalRebateAmt = schdTotalRebateAmt;
    }

    /**
     * <p>应返现本金</p>
     * <p>应返现本金</p>
     */
    public Integer getSchdTotalRebatePrin() {
        return schdTotalRebatePrin;
    }

    /**
     * <p>应返现本金</p>
     * <p>应返现本金</p>
     */
    public void setSchdTotalRebatePrin(Integer schdTotalRebatePrin) {
        this.schdTotalRebatePrin = schdTotalRebatePrin;
    }

    /**
     * <p>应返现利息</p>
     * <p>应返现利息</p>
     */
    public Integer getSchdTotalRebateInt() {
        return schdTotalRebateInt;
    }

    /**
     * <p>应返现利息</p>
     * <p>应返现利息</p>
     */
    public void setSchdTotalRebateInt(Integer schdTotalRebateInt) {
        this.schdTotalRebateInt = schdTotalRebateInt;
    }

    /**
     * <p>应返现担保费</p>
     * <p>应返现担保费</p>
     */
    public Integer getSchdTotalRebateGuarFee() {
        return schdTotalRebateGuarFee;
    }

    /**
     * <p>应返现担保费</p>
     * <p>应返现担保费</p>
     */
    public void setSchdTotalRebateGuarFee(Integer schdTotalRebateGuarFee) {
        this.schdTotalRebateGuarFee = schdTotalRebateGuarFee;
    }

    /**
     * <p>已返现总金额</p>
     * <p>已返现总金额</p>
     */
    public Integer getRebatedAmt() {
        return rebatedAmt;
    }

    /**
     * <p>已返现总金额</p>
     * <p>已返现总金额</p>
     */
    public void setRebatedAmt(Integer rebatedAmt) {
        this.rebatedAmt = rebatedAmt;
    }

    /**
     * <p>已返现本金</p>
     * <p>已返现本金</p>
     */
    public Integer getRebatedPrin() {
        return rebatedPrin;
    }

    /**
     * <p>已返现本金</p>
     * <p>已返现本金</p>
     */
    public void setRebatedPrin(Integer rebatedPrin) {
        this.rebatedPrin = rebatedPrin;
    }

    /**
     * <p>已返现利息</p>
     * <p>已返现利息</p>
     */
    public Integer getRebatedInt() {
        return rebatedInt;
    }

    /**
     * <p>已返现利息</p>
     * <p>已返现利息</p>
     */
    public void setRebatedInt(Integer rebatedInt) {
        this.rebatedInt = rebatedInt;
    }

    /**
     * <p>已返现担保费</p>
     * <p>已返现担保费</p>
     */
    public Integer getRebatedGuarFee() {
        return rebatedGuarFee;
    }

    /**
     * <p>已返现担保费</p>
     * <p>已返现担保费</p>
     */
    public void setRebatedGuarFee(Integer rebatedGuarFee) {
        this.rebatedGuarFee = rebatedGuarFee;
    }

    /**
     * <p>创建人</p>
     * <p>创建人</p>
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * <p>创建人</p>
     * <p>创建人</p>
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * <p>创建时间</p>
     * <p>创建时间</p>
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * <p>创建时间</p>
     * <p>创建时间</p>
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * <p>最后更新时间</p>
     * <p>最后更新时间</p>
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * <p>最后更新时间</p>
     * <p>最后更新时间</p>
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * <p>更新人</p>
     * <p>更新人</p>
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * <p>更新人</p>
     * <p>更新人</p>
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * <p>返现提前结清手续费</p>
     * <p>返现提前结清手续费</p>
     */
    public Integer getSchdTotalRebatePreFee() {
        return schdTotalRebatePreFee;
    }

    /**
     * <p>返现提前结清手续费</p>
     * <p>返现提前结清手续费</p>
     */
    public void setSchdTotalRebatePreFee(Integer schdTotalRebatePreFee) {
        this.schdTotalRebatePreFee = schdTotalRebatePreFee;
    }

    /**
     * <p>已返提前结清手续费</p>
     * <p>已返提前结清手续费</p>
     */
    public Integer getRebatedPreFee() {
        return rebatedPreFee;
    }

    /**
     * <p>已返提前结清手续费</p>
     * <p>已返提前结清手续费</p>
     */
    public void setRebatedPreFee(Integer rebatedPreFee) {
        this.rebatedPreFee = rebatedPreFee;
    }

    /**
     * <p>原始应还保费-24以内</p>
     * <p>原始应还保费-24以内</p>
     */
    public Integer getOrigSchdGuarFeeIn() {
        return origSchdGuarFeeIn;
    }

    /**
     * <p>原始应还保费-24以内</p>
     * <p>原始应还保费-24以内</p>
     */
    public void setOrigSchdGuarFeeIn(Integer origSchdGuarFeeIn) {
        this.origSchdGuarFeeIn = origSchdGuarFeeIn;
    }

    /**
     * <p>原始应还保费-24以外</p>
     * <p>原始应还保费-24以外</p>
     */
    public Integer getOrigSchdGuarFeeOut() {
        return origSchdGuarFeeOut;
    }

    /**
     * <p>原始应还保费-24以外</p>
     * <p>原始应还保费-24以外</p>
     */
    public void setOrigSchdGuarFeeOut(Integer origSchdGuarFeeOut) {
        this.origSchdGuarFeeOut = origSchdGuarFeeOut;
    }

    /**
     * <p>应还总保费-24以内</p>
     * <p>应还总保费-24以内</p>
     */
    public Integer getSchdGuaranteeFeeIn() {
        return schdGuaranteeFeeIn;
    }

    /**
     * <p>应还总保费-24以内</p>
     * <p>应还总保费-24以内</p>
     */
    public void setSchdGuaranteeFeeIn(Integer schdGuaranteeFeeIn) {
        this.schdGuaranteeFeeIn = schdGuaranteeFeeIn;
    }

    /**
     * <p>应还总保费-24以外</p>
     * <p>应还总保费-24以外</p>
     */
    public Integer getSchdGuaranteeFeeOut() {
        return schdGuaranteeFeeOut;
    }

    /**
     * <p>应还总保费-24以外</p>
     * <p>应还总保费-24以外</p>
     */
    public void setSchdGuaranteeFeeOut(Integer schdGuaranteeFeeOut) {
        this.schdGuaranteeFeeOut = schdGuaranteeFeeOut;
    }

    /**
     * <p>应还担保费-24以内</p>
     * <p>应还担保费-24以内</p>
     */
    public Integer getSchdTotalGuarFeeIn() {
        return schdTotalGuarFeeIn;
    }

    /**
     * <p>应还担保费-24以内</p>
     * <p>应还担保费-24以内</p>
     */
    public void setSchdTotalGuarFeeIn(Integer schdTotalGuarFeeIn) {
        this.schdTotalGuarFeeIn = schdTotalGuarFeeIn;
    }

    /**
     * <p>应还担保费-24以外</p>
     * <p>应还担保费-24以外</p>
     */
    public Integer getSchdTotalGuarFeeOut() {
        return schdTotalGuarFeeOut;
    }

    /**
     * <p>应还担保费-24以外</p>
     * <p>应还担保费-24以外</p>
     */
    public void setSchdTotalGuarFeeOut(Integer schdTotalGuarFeeOut) {
        this.schdTotalGuarFeeOut = schdTotalGuarFeeOut;
    }

    /**
     * <p>优惠保费-24以内</p>
     * <p>优惠保费-24以内</p>
     */
    public Integer getCoupGuarFeeIn() {
        return coupGuarFeeIn;
    }

    /**
     * <p>优惠保费-24以内</p>
     * <p>优惠保费-24以内</p>
     */
    public void setCoupGuarFeeIn(Integer coupGuarFeeIn) {
        this.coupGuarFeeIn = coupGuarFeeIn;
    }

    /**
     * <p>优惠保费-24以外</p>
     * <p>优惠保费-24以外</p>
     */
    public Integer getCoupGuarFeeOut() {
        return coupGuarFeeOut;
    }

    /**
     * <p>优惠保费-24以外</p>
     * <p>优惠保费-24以外</p>
     */
    public void setCoupGuarFeeOut(Integer coupGuarFeeOut) {
        this.coupGuarFeeOut = coupGuarFeeOut;
    }

    /**
     * <p>调整保费-24以内</p>
     * <p>调整保费-24以内</p>
     */
    public Integer getAdjGuarFeeIn() {
        return adjGuarFeeIn;
    }

    /**
     * <p>调整保费-24以内</p>
     * <p>调整保费-24以内</p>
     */
    public void setAdjGuarFeeIn(Integer adjGuarFeeIn) {
        this.adjGuarFeeIn = adjGuarFeeIn;
    }

    /**
     * <p>调整保费-24以外</p>
     * <p>调整保费-24以外</p>
     */
    public Integer getAdjGuarFeeOut() {
        return adjGuarFeeOut;
    }

    /**
     * <p>调整保费-24以外</p>
     * <p>调整保费-24以外</p>
     */
    public void setAdjGuarFeeOut(Integer adjGuarFeeOut) {
        this.adjGuarFeeOut = adjGuarFeeOut;
    }

    /**
     * <p>已还担保费-24以内</p>
     * <p>已还担保费-24以内</p>
     */
    public Integer getPaidGuaranteeFeeIn() {
        return paidGuaranteeFeeIn;
    }

    /**
     * <p>已还担保费-24以内</p>
     * <p>已还担保费-24以内</p>
     */
    public void setPaidGuaranteeFeeIn(Integer paidGuaranteeFeeIn) {
        this.paidGuaranteeFeeIn = paidGuaranteeFeeIn;
    }

    /**
     * <p>已还担保费-24以外</p>
     * <p>已还担保费-24以外</p>
     */
    public Integer getPaidGuaranteeFeeOut() {
        return paidGuaranteeFeeOut;
    }

    /**
     * <p>已还担保费-24以外</p>
     * <p>已还担保费-24以外</p>
     */
    public void setPaidGuaranteeFeeOut(Integer paidGuaranteeFeeOut) {
        this.paidGuaranteeFeeOut = paidGuaranteeFeeOut;
    }

    /**
     * <p>未还担保费-24以内</p>
     * <p>未还担保费-24以内</p>
     */
    public Integer getUnpaidGuarFeeIn() {
        return unpaidGuarFeeIn;
    }

    /**
     * <p>未还担保费-24以内</p>
     * <p>未还担保费-24以内</p>
     */
    public void setUnpaidGuarFeeIn(Integer unpaidGuarFeeIn) {
        this.unpaidGuarFeeIn = unpaidGuarFeeIn;
    }

    /**
     * <p>未还担保费-24以外</p>
     * <p>未还担保费-24以外</p>
     */
    public Integer getUnpaidGuarFeeOut() {
        return unpaidGuarFeeOut;
    }

    /**
     * <p>未还担保费-24以外</p>
     * <p>未还担保费-24以外</p>
     */
    public void setUnpaidGuarFeeOut(Integer unpaidGuarFeeOut) {
        this.unpaidGuarFeeOut = unpaidGuarFeeOut;
    }

    /**
     * <p>工单调账金额</p>
     * <p>工单调账金额</p>
     */
    public Integer getAdjustChangeAmt() {
        return adjustChangeAmt;
    }

    /**
     * <p>工单调账金额</p>
     * <p>工单调账金额</p>
     */
    public void setAdjustChangeAmt(Integer adjustChangeAmt) {
        this.adjustChangeAmt = adjustChangeAmt;
    }

    /**
     * <p>原始返现总金额</p>
     * <p>原始返现总金额</p>
     */
    public Integer getOriginRebateAmt() {
        return originRebateAmt;
    }

    /**
     * <p>原始返现总金额</p>
     * <p>原始返现总金额</p>
     */
    public void setOriginRebateAmt(Integer originRebateAmt) {
        this.originRebateAmt = originRebateAmt;
    }

    /**
     * <p>原始返现本金</p>
     * <p>原始返现本金</p>
     */
    public Integer getOriginRebatePrin() {
        return originRebatePrin;
    }

    /**
     * <p>原始返现本金</p>
     * <p>原始返现本金</p>
     */
    public void setOriginRebatePrin(Integer originRebatePrin) {
        this.originRebatePrin = originRebatePrin;
    }

    /**
     * <p>原始返现利息</p>
     * <p>原始返现利息</p>
     */
    public Integer getOriginRebateInt() {
        return originRebateInt;
    }

    /**
     * <p>原始返现利息</p>
     * <p>原始返现利息</p>
     */
    public void setOriginRebateInt(Integer originRebateInt) {
        this.originRebateInt = originRebateInt;
    }

    /**
     * <p>原始返现担保费</p>
     * <p>原始返现担保费</p>
     */
    public Integer getOriginRebateGuarFee() {
        return originRebateGuarFee;
    }

    /**
     * <p>原始返现担保费</p>
     * <p>原始返现担保费</p>
     */
    public void setOriginRebateGuarFee(Integer originRebateGuarFee) {
        this.originRebateGuarFee = originRebateGuarFee;
    }

    /**
     * <p>原始返现提前结清手续费</p>
     * <p>原始返现提前结清手续费</p>
     */
    public Integer getOriginRebatePreFee() {
        return originRebatePreFee;
    }

    /**
     * <p>原始返现提前结清手续费</p>
     * <p>原始返现提前结清手续费</p>
     */
    public void setOriginRebatePreFee(Integer originRebatePreFee) {
        this.originRebatePreFee = originRebatePreFee;
    }

    /**
     * <p>原始返现资产管理咨询费</p>
     * <p>原始返现资产管理咨询费</p>
     */
    public Integer getOriginRebateAmcFee() {
        return originRebateAmcFee;
    }

    /**
     * <p>原始返现资产管理咨询费</p>
     * <p>原始返现资产管理咨询费</p>
     */
    public void setOriginRebateAmcFee(Integer originRebateAmcFee) {
        this.originRebateAmcFee = originRebateAmcFee;
    }

    /**
     * <p>应返现资产管理咨询费</p>
     * <p>应返现资产管理咨询费</p>
     */
    public Integer getSchdTotalRebateAmcFee() {
        return schdTotalRebateAmcFee;
    }

    /**
     * <p>应返现资产管理咨询费</p>
     * <p>应返现资产管理咨询费</p>
     */
    public void setSchdTotalRebateAmcFee(Integer schdTotalRebateAmcFee) {
        this.schdTotalRebateAmcFee = schdTotalRebateAmcFee;
    }

    /**
     * <p>已返资产管理咨询费</p>
     * <p>已返资产管理咨询费</p>
     */
    public Integer getRebatedAmcFee() {
        return rebatedAmcFee;
    }

    /**
     * <p>已返资产管理咨询费</p>
     * <p>已返资产管理咨询费</p>
     */
    public void setRebatedAmcFee(Integer rebatedAmcFee) {
        this.rebatedAmcFee = rebatedAmcFee;
    }
}