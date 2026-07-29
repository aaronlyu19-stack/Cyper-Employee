package cn.caijiajia.user.domain;

import java.util.Date;

/**
 * @author Fcb
 * @date 2019-10-12
 * @description
 */
public class UserFirstLoginRecord {
	/**
	 * 主键id
	 */
	private Long id;

	/**
	 * 用户uid
	 */
	private String uid;

	/**
	 * cjjId
	 */
	private String firstCjjId;

	/**
	 * app名称
	 */
	private String appName;

	/**
	 * 客户端内部版本号
	 */
	private Integer innerAppVersion;

	/**
	 * 操作系统
	 */
	private String osName;

	/**
	 * 省份
	 */
	private String province;

	/**
	 * 城市
	 */
	private String city;

	/**
	 * 渠道
	 */
	private String channel;

	/**
	 * 设备品牌
	 */
	private String brand;

	/**
	 * 首登时间
	 */
	private Date firstLoginAt;

	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 修改时间
	 */
	private Date updatedAt;

	/**
	 * 数据隔离类型，GLOBAL_FIRST_LOGIN：全渠道首登、BY_APP_FIRST_LOGIN：by各种渠道的首登
	 */
	private String isolationType;

	/**
	 * 登录类型
	 */
	private String loginType;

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
		this.uid = uid;
	}

	public String getFirstCjjId() {
		return firstCjjId;
	}

	public void setFirstCjjId(String firstCjjId) {
		this.firstCjjId = firstCjjId;
	}

	public String getAppName() {
		return appName;
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	public Integer getInnerAppVersion() {
		return innerAppVersion;
	}

	public void setInnerAppVersion(Integer innerAppVersion) {
		this.innerAppVersion = innerAppVersion;
	}

	public String getOsName() {
		return osName;
	}

	public void setOsName(String osName) {
		this.osName = osName;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public Date getFirstLoginAt() {
		return firstLoginAt;
	}

	public void setFirstLoginAt(Date firstLoginAt) {
		this.firstLoginAt = firstLoginAt;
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

	public String getIsolationType() {
		return isolationType;
	}

	public void setIsolationType(String isolationType) {
		this.isolationType = isolationType;
	}

	public String getLoginType() {
		return loginType;
	}

	public void setLoginType(String loginType) {
		this.loginType = loginType;
	}

	public UserFirstLoginRecord(String uid, String cjjId, String appName, Integer innerAppVersion, String osName, String province, String city, String channel, String brand, Date firstLoginAt) {
		this.uid = uid;
		this.firstCjjId = cjjId;
		this.appName = appName;
		this.innerAppVersion = innerAppVersion;
		this.osName = osName;
		this.province = province;
		this.city = city;
		this.channel = channel;
		this.brand = brand;
		this.firstLoginAt = firstLoginAt;
	}

	public UserFirstLoginRecord() {
	}
}
