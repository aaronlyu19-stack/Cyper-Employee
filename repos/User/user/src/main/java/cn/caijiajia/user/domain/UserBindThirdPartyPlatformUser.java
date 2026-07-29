package cn.caijiajia.user.domain;

import java.util.Date;

/**
 * 用户绑定第三方平台用户
 */
public class UserBindThirdPartyPlatformUser {
    /**
     * 自增主键
     */
    private Long id;
    /**
     * 还呗用户id
     */
    private String uid;

    /**
     * thirdPartyPlatform
     */
    private String thirdPartyPlatform;

    /**
     * appType
     */
    private String appType;
    /**
     * 用户在这个应用的openid
     */
    private String openId;
    /**
     * 绑定状态（BIND：绑定、UNBIND：解绑）
     */
    private String bindStatus;
    /**
     * 绑定时间
     */
    private Date bindAt;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     *  UserBindThirdPartyPlatformUser
     * @param id 自增主键
     * @param uid 还呗用户id
     * @param thirdPartyPlatform thirdPartyPlatform
     * @param appType appType
     * @param openId 用户在这个应用的openid
     * @param bindStatus 绑定状态
     * @param bindAt 绑定时间
     * @param createdAt 创建时间
     * @param updatedAt 更新时间
     */
    public UserBindThirdPartyPlatformUser(Long id, String uid, String thirdPartyPlatform, String appType, String openId, String bindStatus, Date bindAt, Date createdAt, Date updatedAt) {
        this.id = id;
        this.uid = uid;
        this.thirdPartyPlatform = thirdPartyPlatform;
        this.appType = appType;
        this.openId = openId;
        this.bindStatus = bindStatus;
        this.bindAt = bindAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * 无参构造方法
     */
    public UserBindThirdPartyPlatformUser() {
        super();
    }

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
        this.uid = uid == null ? null : uid.trim();
    }

    public String getThirdPartyPlatform() {
        return thirdPartyPlatform;
    }

    public void setThirdPartyPlatform(String thirdPartyPlatform) {
        this.thirdPartyPlatform = thirdPartyPlatform == null ? null : thirdPartyPlatform.trim();
    }

    public String getAppType() {
        return appType;
    }

    public void setAppType(String appType) {
        this.appType = appType == null ? null : appType.trim();
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId == null ? null : openId.trim();
    }

    public String getBindStatus() {
        return bindStatus;
    }

    public void setBindStatus(String bindStatus) {
        this.bindStatus = bindStatus == null ? null : bindStatus.trim();
    }

    public Date getBindAt() {
        return bindAt;
    }

    public void setBindAt(Date bindAt) {
        this.bindAt = bindAt;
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