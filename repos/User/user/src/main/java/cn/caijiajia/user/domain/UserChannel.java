/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.domain;

import java.util.Date;

/**
 * @author Elliott
 *
 */
public class UserChannel {
	
	private String uid;
	private String mobile;
	private String fromAppName;
	private String channel;
	private Date createdAt;
	
	public UserChannel() {
		
	}
	
	public UserChannel(String uid, String mobile, String fromAppName, String channel) {
		this.uid = uid;
		this.mobile = mobile;
		this.fromAppName = fromAppName;
		this.channel = channel;
	}
	
	/**
	 * @return the uid
	 */
	public String getUid() {
		return uid;
	}
	
	/**
	 * @param uid the uid to set
	 */
	public void setUid(String uid) {
		this.uid = uid;
	}
	
	/**
	 * @return the mobile
	 */
	public String getMobile() {
		return mobile;
	}
	
	/**
	 * @param mobile the mobile to set
	 */
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	
	/**
	 * @return the fromAppName
	 */
	public String getFromAppName() {
		return fromAppName;
	}
	
	/**
	 * @param fromAppName the fromAppName to set
	 */
	public void setFromAppName(String fromAppName) {
		this.fromAppName = fromAppName;
	}
	
	/**
	 * @return the channel
	 */
	public String getChannel() {
		return channel;
	}
	
	/**
	 * @param channel the channel to set
	 */
	public void setChannel(String channel) {
		this.channel = channel;
	}
	
	/**
	 * @return the createdAt
	 */
	public Date getCreatedAt() {
		return createdAt;
	}
	
	/**
	 * @param createdAt the createdAt to set
	 */
	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

}
