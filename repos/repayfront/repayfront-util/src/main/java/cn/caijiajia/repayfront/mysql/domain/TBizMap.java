package cn.caijiajia.repayfront.mysql.domain;

import java.util.Date;
import javax.annotation.Generated;

public class TBizMap {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.key")
    private String key;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.value")
    private String value;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.extend")
    private String extend;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.edition")
    private Integer edition;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_at")
    private Date createdAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_by")
    private String createdBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_at")
    private Date updatedAt;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_by")
    private String updatedBy;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.key")
    public String getKey() {
        return key;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.key")
    public void setKey(String key) {
        this.key = key == null ? null : key.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.value")
    public String getValue() {
        return value;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.value")
    public void setValue(String value) {
        this.value = value == null ? null : value.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.extend")
    public String getExtend() {
        return extend;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.extend")
    public void setExtend(String extend) {
        this.extend = extend == null ? null : extend.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.edition")
    public Integer getEdition() {
        return edition;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.edition")
    public void setEdition(Integer edition) {
        this.edition = edition;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_at")
    public Date getCreatedAt() {
        return createdAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_at")
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_by")
    public String getCreatedBy() {
        return createdBy;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.created_by")
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy == null ? null : createdBy.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_at")
    public Date getUpdatedAt() {
        return updatedAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_at")
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_by")
    public String getUpdatedBy() {
        return updatedBy;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", comments="Source field: biz_map.updated_by")
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy == null ? null : updatedBy.trim();
    }

    /**
     * 白名单状态：ACTIVE-生效中，EXPIRED-已失效
     */
    private String status;

    /**
     * 失效时间（NULL表示永久生效）
     */
    private Date expiredAt;

    /**
     * 失效原因
     */
    private String expiredReason;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? null : status.trim();
    }

    public Date getExpiredAt() {
        return expiredAt;
    }

    public void setExpiredAt(Date expiredAt) {
        this.expiredAt = expiredAt;
    }

    public String getExpiredReason() {
        return expiredReason;
    }

    public void setExpiredReason(String expiredReason) {
        this.expiredReason = expiredReason == null ? null : expiredReason.trim();
    }
}