package cn.caijiajia.user.domain;

import java.util.Date;

public class UserWeixinNewTemp {
    private Long id;

    private String openId;

    private String unionId;

    private String bindFrom;

    private String status;

    private Date createdAt;

    private Date updatedAt;

    public UserWeixinNewTemp(Long id, String openId, String unionId, String bindFrom, String status, Date createdAt, Date updatedAt) {
        this.id = id;
        this.openId = openId;
        this.unionId = unionId;
        this.bindFrom = bindFrom;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UserWeixinNewTemp() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public String getBindFrom() {
        return bindFrom;
    }

    public void setBindFrom(String bindFrom) {
        this.bindFrom = bindFrom == null ? null : bindFrom.trim();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? null : status.trim();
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