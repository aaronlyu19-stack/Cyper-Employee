package cn.caijiajia.user.domain;

import java.util.Date;

/**
 * ThirdPartyPlatformInfo
 */
public class ThirdPartyPlatformInfo {
	private Long id;

	private String thirdPartyPlatform;

	private String appType;

	private String appId;

	private String openId;

	private String unionId;

	private String uid;

	private String nickname;

	private String userInfo;

	private String userSetting;

	private Date createdAt;

	private Date updatedAt;

	/**
	 * ThirdPartyPlatformInfo
	 * @param id id
	 * @param thirdPartyPlatform thirdPartyPlatform
	 * @param appType appType
	 * @param appId appId
	 * @param openId openId
	 * @param unionId unionId
	 * @param uid uid
	 * @param nickname nickname
	 * @param userInfo userInfo
	 * @param userSetting userSetting
	 * @param createdAt createdAt
	 * @param updatedAt updatedAt
	 */
	public ThirdPartyPlatformInfo(Long id, String thirdPartyPlatform, String appType, String appId, String openId, String unionId, String uid, String nickname, String userInfo, String userSetting, Date createdAt, Date updatedAt) {
		this.id = id;
		this.thirdPartyPlatform = thirdPartyPlatform;
		this.appType = appType;
		this.appId = appId;
		this.openId = openId;
		this.unionId = unionId;
		this.uid = uid;
		this.nickname = nickname;
		this.userInfo = userInfo;
		this.userSetting = userSetting;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	/**
	 * ThirdPartyPlatformInfo
	 */
	public ThirdPartyPlatformInfo() {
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

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname == null ? null : nickname.trim();
	}

	public String getUserInfo() {
		return userInfo;
	}

	public void setUserInfo(String userInfo) {
		this.userInfo = userInfo == null ? null : userInfo.trim();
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
}