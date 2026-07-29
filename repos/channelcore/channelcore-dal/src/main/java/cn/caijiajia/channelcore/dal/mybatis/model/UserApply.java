package cn.caijiajia.channelcore.dal.mybatis.model;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Getter
@Setter
@Table(name = "bus_user_apply")
public class UserApply {

    @Id
    private Long id;

    private String serial;

    private String cuid;

    private String uid;

    private String channel;

    private String lawid;

    private String status;

    private Integer creditLimit;

    private String message;

    private String source;

    private String extInfo;

    private Date createdAt;

    private Date updatedAt;

    private Integer assetLimit;

    private Integer lightLimit;

    private String assetAuditStatus;

    private String lightAuditStatus;

    private String firstBusType;

    private Date assetAccountExpireDate;

    private String outerRiskCode;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

    public String getCuid() {
        return cuid;
    }

    public void setCuid(String cuid) {
        this.cuid = cuid;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getLawid() {
        return lawid;
    }

    public void setLawid(String lawid) {
        this.lawid = lawid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(Integer creditLimit) {
        this.creditLimit = creditLimit;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getExtInfo() {
        return extInfo;
    }

    public void setExtInfo(String extInfo) {
        this.extInfo = extInfo;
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

    public Integer getAssetLimit() {
        return assetLimit;
    }

    public void setAssetLimit(Integer assetLimit) {
        this.assetLimit = assetLimit;
    }

    public Integer getLightLimit() {
        return lightLimit;
    }

    public void setLightLimit(Integer lightLimit) {
        this.lightLimit = lightLimit;
    }

    public String getAssetAuditStatus() {
        return assetAuditStatus;
    }

    public void setAssetAuditStatus(String assetAuditStatus) {
        this.assetAuditStatus = assetAuditStatus;
    }

    public String getLightAuditStatus() {
        return lightAuditStatus;
    }

    public void setLightAuditStatus(String lightAuditStatus) {
        this.lightAuditStatus = lightAuditStatus;
    }

    public String getFirstBusType() {
        return firstBusType;
    }

    public void setFirstBusType(String firstBusType) {
        this.firstBusType = firstBusType;
    }

    public Date getAssetAccountExpireDate() {
        return assetAccountExpireDate;
    }

    public void setAssetAccountExpireDate(Date assetAccountExpireDate) {
        this.assetAccountExpireDate = assetAccountExpireDate;
    }
    public String getOuterRiskCode() {
        return outerRiskCode;
    }

    public void setOuterRiskCode(String outerRiskCode) {
        this.outerRiskCode = outerRiskCode;
    }
}