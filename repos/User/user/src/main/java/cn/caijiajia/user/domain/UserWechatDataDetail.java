package cn.caijiajia.user.domain;

import java.util.Date;

public class UserWechatDataDetail {
    private Long id;

    private String batchNo;

    private String uid;

    private String openid;

    private String status;

    private String bindStatus;

    private Date createdAt;

    private Date updatedAt;

    public UserWechatDataDetail(Long id, String batchNo, String uid, String openid, String status, String bindStatus, Date createdAt, Date updatedAt) {
        this.id = id;
        this.batchNo = batchNo;
        this.uid = uid;
        this.openid = openid;
        this.status = status;
        this.bindStatus = bindStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UserWechatDataDetail() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo == null ? null : batchNo.trim();
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid == null ? null : uid.trim();
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid == null ? null : openid.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? null : status.trim();
    }

    public String getBindStatus() {
        return bindStatus;
    }

    public void setBindStatus(String bindStatus) {
        this.bindStatus = bindStatus == null ? null : bindStatus.trim();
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
}