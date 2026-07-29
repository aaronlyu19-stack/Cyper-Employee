/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.domain;

import cn.caijiajia.utils.Utils;

import java.util.Date;

/**
 * @author Martin
 *
 */
public class App {

    private String cjjId;

    private Integer innerAppVersion;

    private String osName;

    private String appName;

    private String tdId;

    private String deviceToken;

    private String pushProvider;

    private Date createdAt;

    private Date updatedAt;

    private String idfaUUID;

    private String imei;

    private String oaid;

    public App() {

    }

    public App(String cjjId, Integer innerAppVersion, String osName, String tdId, String deviceToken,
               String pushProvider, Date createdAt, String idfaUUID, String appName, String imei, String oaid) {
        this.cjjId = cjjId;
        this.innerAppVersion = innerAppVersion;
        this.osName = osName;
        this.tdId = tdId;
        this.deviceToken = deviceToken;
        this.pushProvider = pushProvider;
        this.createdAt = createdAt;
        this.updatedAt = Utils.getCurrentDate();
        this.idfaUUID = idfaUUID;
        this.appName = appName;
        this.imei = imei;
        this.oaid = oaid;
    }

    /**
     * @return the cjjId
     */
    public String getCjjId() {
        return cjjId;
    }

    /**
     * @param cjjId
     *            the cjjId to set
     */
    public void setCjjId(String cjjId) {
        this.cjjId = cjjId;
    }

    /**
     * @return the innerAppVersion
     */
    public Integer getInnerAppVersion() {
        return innerAppVersion;
    }

    /**
     * @param innerAppVersion
     *            the innerAppVersion to set
     */
    public void setInnerAppVersion(Integer innerAppVersion) {
        this.innerAppVersion = innerAppVersion;
    }

    /**
     * @return the osName
     */
    public String getOsName() {
        return osName;
    }

    /**
     * @param osName
     *            the osName to set
     */
    public void setOsName(String osName) {
        this.osName = osName;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    /**
     * @return the tdId
     */
    public String getTdId() {
        return tdId;
    }

    /**
     * @param tdId
     *            the tdId to set
     */
    public void setTdId(String tdId) {
        this.tdId = tdId;
    }

    /**
     * @return the deviceToken
     */
    public String getDeviceToken() {
        return deviceToken;
    }

    /**
     * @param deviceToken
     *            the deviceToken to set
     */
    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }

    /**
     * @return the pushProvider
     */
    public String getPushProvider() {
        return pushProvider;
    }

    /**
     * @param pushProvider
     *            the pushProvider to set
     */
    public void setPushProvider(String pushProvider) {
        this.pushProvider = pushProvider;
    }

    /**
     * @return the createdAt
     */
    public Date getCreatedAt() {
        return createdAt;
    }

    /**
     * @param createdAt
     *            the createdAt to set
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
     * @param updatedAt
     *            the updatedAt to set
     */
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getIdfaUUID() {
        return idfaUUID;
    }

    public void setIdfaUUID(String idfaUUID) {
        this.idfaUUID = idfaUUID;
    }

    /**
     * @return the imei
     */
    public String getImei() {
        return imei;
    }

    /**
     * @param imei the imei to set
     */
    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getOaid() {
        return oaid;
    }

    public void setOaid(String oaid) {
        this.oaid = oaid;
    }
}
