/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.domain;

import java.math.BigInteger;
import java.util.Date;

/**
 * Created by Harry on 2017/6/19.
 */
public class UserLoginRecord {

    private BigInteger id;
    private String uid;
    private String mobile;
    private String cjjId;
    private String appName;
    private String sessionId;
    private String osName;
    private String imei;
    private String idfaUuid;
    private Date createdAt;
    private Date updatedAt;
    private String channel;
    /**
     *经度
     */
    private String longitude;
    /**
     *纬度
     */
    private String latitude;
    /**
     *国家
     */
    private String lbsCountry;
    /**
     *省份
     */
    private String lbsProvince;
    /**
     *城市
     */
    private String lbsCity;
    /**
     *AndroidID(安卓设备唯一标识)
     */
    private String androidId;
    /**
     *品牌
     */
    private String brandName;
    /**
     *制造商
     */
    private String brandManufacturer;
    /**
     *设备型号
     */
    private String deviceModel;
    /**
     *IP地址
     */
    private String clientIp;
    /**
     *设备Wi-Fi 的 SSID
     */
    private String ssid;
    /**
     *设备Wi-Fi 的 BSSID
     */
    private String bssid;

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLbsCountry() {
        return lbsCountry;
    }

    public void setLbsCountry(String lbsCountry) {
        this.lbsCountry = lbsCountry;
    }

    public String getLbsProvince() {
        return lbsProvince;
    }

    public void setLbsProvince(String lbsProvince) {
        this.lbsProvince = lbsProvince;
    }

    public String getLbsCity() {
        return lbsCity;
    }

    public void setLbsCity(String lbsCity) {
        this.lbsCity = lbsCity;
    }

    public String getAndroidId() {
        return androidId;
    }

    public void setAndroidId(String androidId) {
        this.androidId = androidId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getBrandManufacturer() {
        return brandManufacturer;
    }

    public void setBrandManufacturer(String brandManufacturer) {
        this.brandManufacturer = brandManufacturer;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public String getSsid() {
        return ssid;
    }

    public void setSsid(String ssid) {
        this.ssid = ssid;
    }

    public String getBssid() {
        return bssid;
    }

    public void setBssid(String bssid) {
        this.bssid = bssid;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public BigInteger getId() {
        return id;
    }

    public void setId(BigInteger id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getCjjId() {
        return cjjId;
    }

    public void setCjjId(String cjjId) {
        this.cjjId = cjjId;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getOsName() {
        return osName;
    }

    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getIdfaUuid() {
        return idfaUuid;
    }

    public void setIdfaUuid(String idfaUuid) {
        this.idfaUuid = idfaUuid;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}