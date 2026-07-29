package cn.caijiajia.user.domain;

import java.util.Date;

/**
 * ThirdPartyPlatformUser
 */
public class ThirdPartyPlatformUser {
    /**
     *自增主键
     */
    private Long id;
    /**
     *第三方平台类型 TX：腾讯 BD：百度 ZJ：字节 ALI：阿里
     */
    private String thirdPartyPlatform;
    /**
     *应用类型 APP：移动应用 GZH：公众号 MINI_APP：小程序
     */
    private String appType;
    /**
     *应用的appid
     */
    private String appId;
    /**
     *应用的openid
     */
    private String openId;
    /**
     *用户在当前公司的唯一id
     */
    private String unionId;
    /**
     * 还呗用户id（冗余）
     */
    private String uid;
    /**
     *状态（废弃）
     */
    private String status;
    /**
     *第三方的用户设置
     */
    private String userSetting;
    /**
     *创建时间
     */
    private Date createdAt;
    /**
     *更新时间
     */
    private Date updatedAt;
    /**
     *第三方的用户信息
     */
    private String userInfo;

    /**
     * 构造函数
     * @param id 自增主键
     * @param thirdPartyPlatform 第三方平台类型 TX：腾讯 BD：百度 ZJ：字节 ALI：阿里
     * @param appType 应用类型 APP：移动应用 GZH：公众号 MINI_APP：小程序
     * @param appId 应用的appid
     * @param openId 应用的openid
     * @param unionId 用户在当前公司的唯一id
     * @param uid 还呗用户id（冗余）
     * @param status 状态（废弃）
     * @param userSetting 第三方的用户设置
     * @param createdAt 创建时间
     * @param updatedAt 更新时间
     * @param userInfo 第三方的用户信息
     */
    public ThirdPartyPlatformUser(Long id, String thirdPartyPlatform, String appType, String appId, String openId, String unionId, String uid, String status, String userSetting, Date createdAt, Date updatedAt, String userInfo) {
        this.id = id;
        this.thirdPartyPlatform = thirdPartyPlatform;
        this.appType = appType;
        this.appId = appId;
        this.openId = openId;
        this.unionId = unionId;
        this.uid = uid;
        this.status = status;
        this.userSetting = userSetting;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.userInfo = userInfo;
    }


    /**
     * 构造函数
     * @param id 自增主键
     * @param thirdPartyPlatform 第三方平台类型 TX：腾讯 BD：百度 ZJ：字节 ALI：阿里
     * @param appType 应用类型 APP：移动应用 GZH：公众号 MINI_APP：小程序
     * @param appId 应用的appid
     * @param openId 应用的openid
     * @param unionId 用户在当前公司的唯一id
     * @param uid 还呗用户id（冗余）
     * @param status 状态（废弃）
     * @param userSetting 第三方的用户设置
     * @param createdAt 创建时间
     * @param updatedAt 更新时间
     */
    public ThirdPartyPlatformUser(Long id, String thirdPartyPlatform, String appType, String appId, String openId, String unionId, String uid, String status, String userSetting, Date createdAt, Date updatedAt) {
        this.id = id;
        this.thirdPartyPlatform = thirdPartyPlatform;
        this.appType = appType;
        this.appId = appId;
        this.openId = openId;
        this.unionId = unionId;
        this.uid = uid;
        this.status = status;
        this.userSetting = userSetting;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    /**
     * 无参构造方法
     */
    public ThirdPartyPlatformUser() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId == null ? null : appId.trim();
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? null : status.trim();
    }

    public String getUserSetting() {
        return userSetting;
    }

    public void setUserSetting(String userSetting) {
        this.userSetting = userSetting == null ? null : userSetting.trim();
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

    public String getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(String userInfo) {
        this.userInfo = userInfo == null ? null : userInfo.trim();
    }
}