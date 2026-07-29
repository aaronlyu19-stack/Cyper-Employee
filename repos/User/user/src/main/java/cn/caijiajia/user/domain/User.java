/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.domain;

import cn.caijiajia.user.common.constant.Meta;
import lombok.ToString;

import java.util.Date;

/**
 * @author Elliott
 *
 */
@ToString
public class User {
	
	private String uid;
	private String mobile;
	private String nickname;
	private String gender;
	private String province;
	private String city;
	private String avatar;
	private String signature;
	private Date createdAt;
	private Date updatedAt;
	private String fromAppName;
	private String referer;
	private Meta.Status status;
	private String firstCjjId;

	public Date getFirstLoginAt() {
		return firstLoginAt;
	}

	public void setFirstLoginAt(Date firstLoginAt) {
		this.firstLoginAt = firstLoginAt;
	}

	private Date firstLoginAt;
	private Integer brPaySetFlag;
	private String email;
	private String recommendSwitch;


	public String getRecommendSwitch() {
		return recommendSwitch;
	}

	public void setRecommendSwitch(String recommendSwitch) {
		this.recommendSwitch = recommendSwitch;
	}


	public User() {
	}

	public User(String uid, String mobile) {
		this.uid = uid;
		this.mobile = mobile;
	}

	public Meta.Status getStatus() {
		return status;
	}

	public void setStatus(Meta.Status status) {
		this.status = status;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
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

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public String getSignature() {
		return signature;
	}

	public void setSignature(String signature) {
		this.signature = signature;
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

	public String getFromAppName() {
		return fromAppName;
	}

	public void setFromAppName(String fromAppName) {
		this.fromAppName = fromAppName;
	}
	
	public String getReferer() {
		return referer;
	}

	public void setReferer(String referer) {
		this.referer = referer;
	}

	/**
	 * @return the firstCjjId
	 */
	public String getFirstCjjId() {
		return firstCjjId;
	}

	/**
	 * @param firstCjjId the firstCjjId to set
	 */
	public void setFirstCjjId(String firstCjjId) {
		this.firstCjjId = firstCjjId;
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
