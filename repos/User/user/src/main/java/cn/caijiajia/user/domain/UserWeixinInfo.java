package cn.caijiajia.user.domain;

import java.util.Date;

public class UserWeixinInfo {
    private Integer id;

    private String openId;

    private String unionId;

    private String uid;

    private String userInfo;

    private Date createdAt;

    private Date updatedAt;

    private Date bindAt;

    private Boolean bindStatus;

    public UserWeixinInfo(Integer id, String openId, String unionId, String uid, String userInfo, Date createdAt, Date updatedAt, Date bindAt, Boolean bindStatus) {
        this.id = id;
        this.openId = openId;
        this.unionId = unionId;
        this.uid = uid;
        this.userInfo = userInfo;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.bindAt = bindAt;
        this.bindStatus = bindStatus;
    }

    public UserWeixinInfo() {
        super();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId == null ? null : openId.trim();
    }

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId == null ? null : unionId.trim();
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid == null ? null : uid.trim();
    }

    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        this.userInfo = userInfo == null ? null : userInfo.trim();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Date getBindAt() {
        return bindAt;
    }

    public void setBindAt(Date bindAt) {
        this.bindAt = bindAt;
    }

    public Boolean getBindStatus() {
        return bindStatus;
    }

    public void setBindStatus(Boolean bindStatus) {
        this.bindStatus = bindStatus;
    }
}