package cn.caijiajia.user.domain;

import java.util.Date;

public class UserLockRegister {
    private Integer id;

    private String uid;

    private String mobile;

    private Boolean lockStatus;

    private Date updatedAt;

    private Date createdAt;

    public UserLockRegister(Integer id, String uid, String mobile, Boolean lockStatus, Date updatedAt, Date createdAt) {
        this.id = id;
        this.uid = uid;
        this.mobile = mobile;
        this.lockStatus = lockStatus;
        this.updatedAt = updatedAt;
        this.createdAt = createdAt;
    }

    public UserLockRegister() {
        super();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid == null ? null : uid.trim();
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile == null ? null : mobile.trim();
    }

    public Boolean getLockStatus() {
        return lockStatus;
    }

    public void setLockStatus(Boolean lockStatus) {
        this.lockStatus = lockStatus;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}