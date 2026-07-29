package cn.caijiajia.customercenter.migration.bo.card;

import java.util.Date;

/**
 * 原有card系统查询user返回
 *
 * @author 黄昊
 * @date 2024/8/30 2:13 PM
 */
public class UserBo {


    public static final Integer SYNC = 1;//已同步
    public static final Integer UNSYNC = 0;//未同步

    private Integer id;
    private String uid;
    private String name;
    private Integer certificateType;
    private String certificateNo;
    private String fromAppName;
    private Date createdAt;
    private Date updatedAt;
    private Integer syncStatus = UNSYNC;

    public UserBo() {

    }

    public UserBo(String uid, String name, Integer certificateType, String certificateNo, String fromAppName, Integer syncStatus) {
        this.uid = uid;
        this.name = name;
        this.certificateNo = certificateNo;
        this.certificateType = certificateType;
        this.fromAppName = fromAppName;
        this.syncStatus = syncStatus;
    }

    /**
     * @return the certificateNo
     */
    public String getCertificateNo() {
        return certificateNo;
    }

    /**
     * @param certificateNo the certificateNo to set
     */
    public void setCertificateNo(String certificateNo) {
        this.certificateNo = certificateNo;
    }

    /**
     * @return the id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id the id to set
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return the uid
     */
    public String getUid() {
        return uid;
    }

    /**
     * @param uid the uid to set
     */
    public void setUid(String uid) {
        this.uid = uid;
    }

    /**
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return the certificateType
     */
    public Integer getCertificateType() {
        return certificateType;
    }

    /**
     * @param certificateType the certificateType to set
     */
    public void setCertificateType(Integer certificateType) {
        this.certificateType = certificateType;
    }

    /**
     * @return the fromAppName
     */
    public String getFromAppName() {
        return fromAppName;
    }

    /**
     * @param fromAppName the fromAppName to set
     */
    public void setFromAppName(String fromAppName) {
        this.fromAppName = fromAppName;
    }

    /**
     * @return the createdAt
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @param createdAt the createdAt to set
     */
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @return the updatedAt
     */
    public Date getUpdatedAt() {
        return updatedAt;
    }

    /**
     * @param updatedAt the updatedAt to set
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * @return the syncStatus
     */
    public Integer getSyncStatus() {
        return syncStatus;
    }

    /**
     * @param syncStatus the syncStatus to set
     */
    public void setSyncStatus(Integer syncStatus) {
        this.syncStatus = syncStatus;
    }
}
