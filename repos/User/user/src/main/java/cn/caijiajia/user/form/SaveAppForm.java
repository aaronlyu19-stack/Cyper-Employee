/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.form;

import javax.validation.constraints.NotNull;

/**
 * @author QianMee
 *
 */
public class SaveAppForm extends AppBasic {

	@NotNull(message="innerAppVersion cannot be null")
	//TODO:校验innerAppVersion是数字
	private Integer innerAppVersion;

	@NotNull(message="os cannot be null")
	//TODO:校验os的值为"a", "i", @Pattern(regexp="a|i", message="os value is invalid.")
	private String osName;
	
	//推送提供商
	//@NotNull(message="pushProvider cannot be null")
	private String pushProvider;
	
	//@NotNull(message="deviceToken cannot be null")
	private String deviceToken;
	
	private String idfaUUID;

	private String imei;

	private String builtInChannel;

	private String oaid;

    public String getAndroidId() {
        return androidId;
    }

    public void setAndroidId(String androidId) {
        this.androidId = androidId;
    }

    private String androidId;

	/**
	 * @return the innerAppVersion
	 */
	public Integer getInnerAppVersion() {
		return innerAppVersion;
	}

	/**
	 * @param innerAppVersion the innerAppVersion to set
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
	 * @param osName the osName to set
	 */
	public void setOsName(String osName) {
		this.osName = osName;
	}

	/**
	 * @return the pushProvider
	 */
	public String getPushProvider() {
		return pushProvider;
	}

	/**
	 * @param pushProvider the pushProvider to set
	 */
	public void setPushProvider(String pushProvider) {
		this.pushProvider = pushProvider;
	}

	/**
	 * @return the deviceToken
	 */
	public String getDeviceToken() {
		return deviceToken;
	}

	/**
	 * @param deviceToken the deviceToken to set
	 */
	public void setDeviceToken(String deviceToken) {
		this.deviceToken = deviceToken;
	}

	public String getIdfaUUID() {
		return idfaUUID;
	}

	public void setIdfaUUID(String idfaUUID) {
		this.idfaUUID = idfaUUID;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	/**
	 * @return the builtInChannel
	 */
	public String getBuiltInChannel() {
		return builtInChannel;
	}

	/**
	 * @param builtInChannel the builtInChannel to set
	 */
	public void setBuiltInChannel(String builtInChannel) {
		this.builtInChannel = builtInChannel;
	}

	public String getOaid() {
		return oaid;
	}

	public void setOaid(String oaid) {
		this.oaid = oaid;
	}
}
