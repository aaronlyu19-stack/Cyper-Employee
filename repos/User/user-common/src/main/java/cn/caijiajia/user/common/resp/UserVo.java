/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.common.resp;

import cn.caijiajia.user.common.constant.Meta;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author Elliott
 *
 */
public class UserVo {
	private String uid;
	private String mobile;
	private String nickname;
	private String avatar;
	private String signature;
	private Boolean transPwdSetFlag;

	public Date getFirstLoginAt() {
		return firstLoginAt;
	}

	public void setFirstLoginAt(Date firstLoginAt) {
		this.firstLoginAt = firstLoginAt;
	}

	private Date firstLoginAt;
	private Date createdAt;
	private Date updatedAt;

	// 登录时颁发的token和sessionId
	private String userToken;
	private String sessionId;
	private String trustToken;
	private String longSessionId;
	
	// 还呗 uid 和 sessionId
	private String hbUid;
	private String hbSessionId;
	
	// 客户端登录后的提示信息
	private String tip;
	
	private Meta.Status status;

    private String fromAppName;
    private String[] bindWeixin;

	private Integer brPaySetFlag;
	private String email;

	/**
	 * 用户是否可用
	 * true：可用
	 * false：不可用
	 * 空：未设置值
	 */
	private Boolean userAvailable;

	public Boolean getUserAvailable() {
		return userAvailable;
	}
	public void setUserAvailable(Boolean userAvailable) {
		this.userAvailable = userAvailable;
	}
	// 暂时保留，否则老客户端crash...
    private List<Object> thirdParties = new ArrayList<Object>();
	public List<Object> getThirdParties() {
		return thirdParties;
	}
	public void setThirdParties(List<Object> thirdParties) {
		this.thirdParties = thirdParties;
	}

	public String getTrustToken() {
		return trustToken;
	}

	public void setTrustToken(String trustToken) {
		this.trustToken = trustToken;
	}

	public String getLongSessionId() {
		return longSessionId;
	}

	public void setLongSessionId(String longSessionId) {
		this.longSessionId = longSessionId;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getNickname() {
		return nickname;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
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
	
	public Boolean getTransPwdSetFlag() {
		return transPwdSetFlag;
	}

	public void setTransPwdSetFlag(Boolean transPwdSetFlag) {
		this.transPwdSetFlag = transPwdSetFlag;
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

	public String getUserToken() {
		return userToken;
	}

	public void setUserToken(String userToken) {
		this.userToken = userToken;
	}

	public String getHbUid() {
		return hbUid;
	}

	public void setHbUid(String hbUid) {
		this.hbUid = hbUid;
	}

	public String getHbSessionId() {
		return hbSessionId;
	}

	public void setHbSessionId(String hbSessionId) {
		this.hbSessionId = hbSessionId;
	}

	public String getTip() {
		return tip;
	}

	public void setTip(String tip) {
		this.tip = tip;
	}
	
	public Meta.Status getStatus() {
		return status;
	}

	public void setStatus(Meta.Status status) {
		this.status = status;
	}

    public String getFromAppName() {
        return fromAppName;
    }

    public void setFromAppName(String fromAppName) {
        this.fromAppName = fromAppName;
    }

	public String[] getBindWeixin() {
		return bindWeixin;
	}

	public void setBindWeixin(String[] bindWeixin) {
		this.bindWeixin = bindWeixin;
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
