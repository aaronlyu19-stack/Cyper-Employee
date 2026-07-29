/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.common.req;

/**
 * @author Elliott
 *
 */
public class DeviceInfo {
	private TraceBo traceBo;
	private String cjjId;
	private String altitude;
	private String appName = "latte";
	private String appVersion;
	private String brand;
	private String bssi;
	private String channel;
	private String city;
	private String clientIp;
	private String clientMac;
	private String country;
	private String cpuAbi;
	private String cpuSerial;
	private String density;
	private String deviceId;
	private String deviceToken;
	private String fingerprint;
	private String heightPixels;
	private String oaid;
	private String iccid;
	private String idfaUuid;
	private String imei;
	private String imsi;
	private String innerAppVersion;
	private String isJailBreak;
	private String isRoot;
	private String isVirtual;
	private String latitude;
	private String longitude;
	private String manufacturer;
	private String mobile;
	private String model;
	private String networkType;
	private String osName;
	private String osVersion;
	private String province;
	private String pushProvider;
	private String ssid;
	private String startUid;
	private String tdid;
	private String userPhoneName;
	private String widthPixels;
	private String androidId;

	public TraceBo getTraceBo() {
		return traceBo;
	}

	public void setTraceBo(TraceBo traceBo) {
		this.traceBo = traceBo;
	}

	public String getCjjId() {
		return cjjId;
	}

	public void setCjjId(String cjjId) {
		this.cjjId = cjjId;
	}

	public String getAltitude() {
		return altitude;
	}
	
	public void setAltitude(String altitude) {
		this.altitude = altitude;
	}

	public String getAppName() {
		return appName;
	}

	public String getAppVersion() {
		return appVersion;
	}

	public void setAppVersion(String appVersion) {
		this.appVersion = appVersion;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getBssi() {
		return bssi;
	}

	public void setBssi(String bssi) {
		this.bssi = bssi;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getClientIp() {
		return clientIp;
	}

	public void setClientIp(String clientIp) {
		this.clientIp = clientIp;
	}

	public String getClientMac() {
		return clientMac;
	}

	public void setClientMac(String clientMac) {
		this.clientMac = clientMac;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getCpuAbi() {
		return cpuAbi;
	}

	public void setCpuAbi(String cpuAbi) {
		this.cpuAbi = cpuAbi;
	}

	public String getCpuSerial() {
		return cpuSerial;
	}

	public void setCpuSerial(String cpuSerial) {
		this.cpuSerial = cpuSerial;
	}

	public String getDensity() {
		return density;
	}

	public void setDensity(String density) {
		this.density = density;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getDeviceToken() {
		return deviceToken;
	}

	public void setDeviceToken(String deviceToken) {
		this.deviceToken = deviceToken;
	}

	public String getFingerprint() {
		return fingerprint;
	}

	public void setFingerprint(String fingerprint) {
		this.fingerprint = fingerprint;
	}

	public String getHeightPixels() {
		return heightPixels;
	}

	public void setHeightPixels(String heightPixels) {
		this.heightPixels = heightPixels;
	}

	public String getIccid() {
		return iccid;
	}

	public void setIccid(String iccid) {
		this.iccid = iccid;
	}

	public String getIdfaUuid() {
		return idfaUuid;
	}

	public void setIdfaUuid(String idfaUuid) {
		this.idfaUuid = idfaUuid;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getImsi() {
		return imsi;
	}

	public void setImsi(String imsi) {
		this.imsi = imsi;
	}

	public String getInnerAppVersion() {
		return innerAppVersion;
	}

	public void setInnerAppVersion(String innerAppVersion) {
		this.innerAppVersion = innerAppVersion;
	}

	public String getIsJailBreak() {
		return isJailBreak;
	}

	public void setIsJailBreak(String isJailBreak) {
		this.isJailBreak = isJailBreak;
	}

	public String getIsRoot() {
		return isRoot;
	}

	public void setIsRoot(String isRoot) {
		this.isRoot = isRoot;
	}

	public String getIsVirtual() {
		return isVirtual;
	}

	public void setIsVirtual(String isVirtual) {
		this.isVirtual = isVirtual;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getManufacturer() {
		return manufacturer;
	}

	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public String getNetworkType() {
		return networkType;
	}

	public void setNetworkType(String networkType) {
		this.networkType = networkType;
	}

	public String getOsName() {
		return osName;
	}

	public void setOsName(String osName) {
		this.osName = osName;
	}

	public String getOsVersion() {
		return osVersion;
	}

	public void setOsVersion(String osVersion) {
		this.osVersion = osVersion;
	}

	public String getProvince() {
		return province;
	}

	public void setProvince(String province) {
		this.province = province;
	}

	public String getPushProvider() {
		return pushProvider;
	}

	public void setPushProvider(String pushProvider) {
		this.pushProvider = pushProvider;
	}

	public String getSsid() {
		return ssid;
	}

	public void setSsid(String ssid) {
		this.ssid = ssid;
	}

	public String getStartUid() {
		return startUid;
	}

	public void setStartUid(String startUid) {
		this.startUid = startUid;
	}

	public String getTdid() {
		return tdid;
	}

	public void setTdid(String tdid) {
		this.tdid = tdid;
	}

	public String getUserPhoneName() {
		return userPhoneName;
	}

	public void setUserPhoneName(String userPhoneName) {
		this.userPhoneName = userPhoneName;
	}

	public String getWidthPixels() {
		return widthPixels;
	}

	public void setWidthPixels(String widthPixels) {
		this.widthPixels = widthPixels;
	}

	public String getAndroidId() {
		return androidId;
	}

	public void setAndroidId(String androidId) {
		this.androidId = androidId;
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	public void setOaid(String oaid) {
		this.oaid = oaid;
	}
}
