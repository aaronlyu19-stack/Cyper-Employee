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

/**
 * @author Elliott
 *
 */
public class UserProfileForm extends UidForm {
	private String nickname;
	private String signature;
	private String avatar;
	private Integer brPaySetFlag;
	private String email;
	/**
	 * 签的生物识别协议是面容协议，还是指纹协议。
	 */
	private String biometricType;
	/**
	 * 生物识别协议类型-指纹
	 */
	public static final String BIOMETRIC_TYPE_FINGERPRINT = "fingerprint";
	/**
	 * 生物识别协议类型-面容
	 */
	public static final String BIOMETRIC_TYPE_FACE = "face";


	public String getBiometricType() {
		return biometricType;
	}

	public void setBiometricType(String biometricType) {
		this.biometricType = biometricType;
	}

	public String getNickname() {
		return nickname;
	}
	
	public void setNickname(String nickname) {
		this.nickname = nickname;
	}
	
	public String getSignature() {
		return signature;
	}
	
	public void setSignature(String signature) {
		this.signature = signature;
	}

	/**
	 * Gets avatar URL.
	 * @return
	 */
	public String getAvatar() {
		return avatar;
	}

	/**
	 * Sets avatar URL.
	 * @param avatar
	 */
	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public Integer getBrPaySetFlag() {
		return brPaySetFlag;
	}

	public void setBrPaySetFlag(Integer brPaySetFlag) {
		this.brPaySetFlag = brPaySetFlag;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
