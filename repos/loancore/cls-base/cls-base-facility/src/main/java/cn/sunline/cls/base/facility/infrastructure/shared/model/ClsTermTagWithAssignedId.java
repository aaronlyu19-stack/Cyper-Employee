package cn.sunline.cls.base.facility.infrastructure.shared.model;


import java.io.Serializable;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import cn.sunline.common.annotation.LogicalName;

/**
 * @author kite-maven-plugin
 * 期供资产打标表
 */
@SuppressWarnings("serial")
@Entity
@LogicalName("期供资产打标表")
@DynamicInsert(true)
@DynamicUpdate(true)
@Table(name = "cls_term_tag")
public class ClsTermTagWithAssignedId implements Serializable {

    @Id
    @LogicalName("ID")
    @Column(name = "id", nullable = false)
    private Long id;

    @LogicalName("借据期供编号")
    @Column(name = "term_id", nullable = false, length = 45)
    private String termId;

    @LogicalName("借据号")
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;

    @LogicalName("过程标类型")
    @Column(name = "process_tag_type", nullable = true, length = 32)
    private String processTagType;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("过程标打标时间")
    @Column(name = "process_tag_time", nullable = true)
    private Date processTagTime;

    @Lob
    @LogicalName("过程表内容")
    @Column(name = "process_tag_content", nullable = true, length = 0)
    private String processTagContent;

    @LogicalName("处理标类型")
    @Column(name = "handle_tag_type", nullable = true, length = 32)
    private String handleTagType;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("处理标打标时间")
    @Column(name = "handle_tag_time", nullable = true)
    private Date handleTagTime;

    @Lob
    @LogicalName("处理标内容")
    @Column(name = "handle_tag_content", nullable = true, length = 0)
    private String handleTagContent;

    @LogicalName("创建人")
    @Column(name = "created_by", nullable = false, length = 32)
    private String createdBy;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("创建时间")
    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @LogicalName("更新人")
    @Column(name = "updated_by", nullable = false, length = 32)
    private String updatedBy;

    @Temporal(value = TemporalType.TIMESTAMP)
    @LogicalName("更新时间")
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;

    @LogicalName("乐观锁版本号")
    @Column(name = "jpa_version", nullable = false)
    @Version
    private Integer jpaVersion;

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
     * <p>过程标类型</p>
     */
    public String getProcessTagType() {
        return processTagType;
    }

    /**
     * <p>过程标类型</p>
     */
    public void setProcessTagType(String processTagType) {
        this.processTagType = processTagType;
    }

    /**
     * <p>过程标打标时间</p>
     */
    public Date getProcessTagTime() {
        return processTagTime;
    }

    /**
     * <p>过程标打标时间</p>
     */
    public void setProcessTagTime(Date processTagTime) {
        this.processTagTime = processTagTime;
    }

    /**
     * <p>过程表内容</p>
     */
    public String getProcessTagContent() {
        return processTagContent;
    }

    /**
     * <p>过程表内容</p>
     */
    public void setProcessTagContent(String processTagContent) {
        this.processTagContent = processTagContent;
    }

    /**
     * <p>处理标类型</p>
     */
    public String getHandleTagType() {
        return handleTagType;
    }

    /**
     * <p>处理标类型</p>
     */
    public void setHandleTagType(String handleTagType) {
        this.handleTagType = handleTagType;
    }

    /**
     * <p>处理标打标时间</p>
     */
    public Date getHandleTagTime() {
        return handleTagTime;
    }

    /**
     * <p>处理标打标时间</p>
     */
    public void setHandleTagTime(Date handleTagTime) {
        this.handleTagTime = handleTagTime;
    }

    /**
     * <p>处理标内容</p>
     */
    public String getHandleTagContent() {
        return handleTagContent;
    }

    /**
     * <p>处理标内容</p>
     */
    public void setHandleTagContent(String handleTagContent) {
        this.handleTagContent = handleTagContent;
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