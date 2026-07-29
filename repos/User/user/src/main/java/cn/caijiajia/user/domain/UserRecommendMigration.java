package cn.caijiajia.user.domain;

import java.util.Date;
/**
 * 用户个性化推荐基础信息维护表，
 */
public class UserRecommendMigration {
    /**
    * 主键
    */
    private Long id;

    /**
    * 用户uid
    */
    private String uid;

    /**
    * 开关打开，1打开，0关闭
    */
    private Byte openSwitch;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 创建人uid
    */
    private String createdBy;

    /**
    * 修改时间
    */
    private Date updatedAt;

    /**
    * 更改人uid
    */
    private String updatedBy;

    /**
    * 是否已迁移
    */
    private Boolean migrated;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public Byte getOpenSwitch() {
        return openSwitch;
    }

    public void setOpenSwitch(Byte openSwitch) {
        this.openSwitch = openSwitch;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Boolean getMigrated() {
        return migrated;
    }

    public void setMigrated(Boolean migrated) {
        this.migrated = migrated;
    }
}