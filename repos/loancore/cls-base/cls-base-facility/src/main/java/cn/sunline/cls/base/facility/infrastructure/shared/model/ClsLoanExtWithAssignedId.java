package cn.sunline.cls.base.facility.infrastructure.shared.model;


import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import cn.sunline.common.annotation.LogicalName;

/**
 * @author kite-maven-plugin
 * 借据扩展表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("借据扩展表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_loan_ext")
public class ClsLoanExtWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("借据号")
    @Column(name = "bill_no", nullable = true, length = 45)
    private String billNo;

    @LogicalName("LPR实时值")
    @Column(name = "lpr", nullable = true, precision = 12, scale = 8)
    private BigDecimal lpr;

    @LogicalName("综合费率上限")
    @Column(name = "upper_limit_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal upperLimitRate;

    @LogicalName("扩展json")
    @Column(name = "extension", nullable = true, length = 4000)
    private String extension;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("创建时间")
    @Column(name = "created_at", nullable = true)
    private Date createdAt;

    @LogicalName("创建人")
    @Column(name = "created_by", nullable = true, length = 32)
    private String createdBy;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("更新时间")
    @Column(name = "updated_at", nullable = true)
    private Date updatedAt;

    @LogicalName("更新人")
    @Column(name = "updated_by", nullable = true, length = 32)
    private String updatedBy;

    @LogicalName("乐观锁版本号")
    @Column(name = "jpa_version", nullable = true)
    @Version
    private Integer jpaVersion;

    @LogicalName("原始借款本金")
    @Column(name = "orig_lend_prin", nullable = true, precision = 19, scale = 0)
    private BigDecimal origLendPrin;

    @LogicalName("原始借款利息")
    @Column(name = "orig_lend_int", nullable = true, precision = 19, scale = 0)
    private BigDecimal origLendInt;

    @LogicalName("原始借款担保费")
    @Column(name = "orig_lend_guar_fee", nullable = true, precision = 19, scale = 0)
    private BigDecimal origLendGuarFee;

    @LogicalName("用户id")
    @Column(name = "uid", nullable = true, length = 36)
    private String uid;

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
     * <p>借据号</p>
     */
    public String getBillNo() {
        return billNo;
    }

    /**
     * <p>借据号</p>
     */
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    /**
     * <p>LPR实时值</p>
     */
    public BigDecimal getLpr() {
        return lpr;
    }

    /**
     * <p>LPR实时值</p>
     */
    public void setLpr(BigDecimal lpr) {
        this.lpr = lpr;
    }

    /**
     * <p>综合费率上限</p>
     */
    public BigDecimal getUpperLimitRate() {
        return upperLimitRate;
    }

    /**
     * <p>综合费率上限</p>
     */
    public void setUpperLimitRate(BigDecimal upperLimitRate) {
        this.upperLimitRate = upperLimitRate;
    }

    /**
     * <p>扩展json</p>
     */
    public String getExtension() {
        return extension;
    }

    /**
     * <p>扩展json</p>
     */
    public void setExtension(String extension) {
        this.extension = extension;
    }

    /**
     * <p>创建时间</p>
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * <p>创建时间</p>
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * <p>创建人</p>
     */
    public String getCreatedBy() {
        return createdBy;
    }

    /**
     * <p>创建人</p>
     */
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    /**
     * <p>更新时间</p>
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * <p>更新时间</p>
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * <p>更新人</p>
     */
    public String getUpdatedBy() {
        return updatedBy;
    }

    /**
     * <p>更新人</p>
     */
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    /**
     * <p>乐观锁版本号</p>
     */
    public Integer getJpaVersion() {
        return jpaVersion;
    }

    /**
     * <p>乐观锁版本号</p>
     */
    public void setJpaVersion(Integer jpaVersion) {
        this.jpaVersion = jpaVersion;
    }

    /**
     * <p>原始借款本金</p>
     */
    public BigDecimal getOrigLendPrin() {
        return origLendPrin;
    }

    /**
     * <p>原始借款本金</p>
     */
    public void setOrigLendPrin(BigDecimal origLendPrin) {
        this.origLendPrin = origLendPrin;
    }

    /**
     * <p>原始借款利息</p>
     */
    public BigDecimal getOrigLendInt() {
        return origLendInt;
    }

    /**
     * <p>原始借款利息</p>
     */
    public void setOrigLendInt(BigDecimal origLendInt) {
        this.origLendInt = origLendInt;
    }

    /**
     * <p>原始借款担保费</p>
     */
    public BigDecimal getOrigLendGuarFee() {
        return origLendGuarFee;
    }

    /**
     * <p>原始借款担保费</p>
     */
    public void setOrigLendGuarFee(BigDecimal origLendGuarFee) {
        this.origLendGuarFee = origLendGuarFee;
    }

    /**
     * <p>用户id</p>
     * <p>用户id</p>
     */
    public String getUid() {
        return uid;
    }

    /**
     * <p>用户id</p>
     * <p>用户id</p>
     */
    public void setUid(String uid) {
        this.uid = uid;
    }

}