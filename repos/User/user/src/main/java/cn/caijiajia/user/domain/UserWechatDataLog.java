package cn.caijiajia.user.domain;

import java.util.Date;

public class UserWechatDataLog {
    private Long id;

    private String batchNo;

    private String auditStatus;

    private String type;

    private Integer totalNum;

    private Integer successNum;

    private Integer failNum;

    private Date createdAt;

    private Date updatedAt;

    private String operator;

    private String reviewer;

    private String userData;

    public UserWechatDataLog(Long id, String batchNo, String auditStatus, String type, Integer totalNum, Integer successNum, Integer failNum, Date createdAt, Date updatedAt, String operator, String reviewer, String userData) {
        this.id = id;
        this.batchNo = batchNo;
        this.auditStatus = auditStatus;
        this.type = type;
        this.totalNum = totalNum;
        this.successNum = successNum;
        this.failNum = failNum;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.operator = operator;
        this.reviewer = reviewer;
        this.userData = userData;
    }

    public UserWechatDataLog() {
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

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus == null ? null : auditStatus.trim();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type == null ? null : type.trim();
    }

    public Integer getTotalNum() {
        return totalNum;
    }

    public void setTotalNum(Integer totalNum) {
        this.totalNum = totalNum;
    }

    public Integer getSuccessNum() {
        return successNum;
    }

    public void setSuccessNum(Integer successNum) {
        this.successNum = successNum;
    }

    public Integer getFailNum() {
        return failNum;
    }

    public void setFailNum(Integer failNum) {
        this.failNum = failNum;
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

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator == null ? null : operator.trim();
    }

    public String getReviewer() {
        return reviewer;
    }

    public void setReviewer(String reviewer) {
        this.reviewer = reviewer == null ? null : reviewer.trim();
    }

    public String getUserData() {
        return userData;
    }

    public void setUserData(String userData) {
        this.userData = userData == null ? null : userData.trim();
    }
}