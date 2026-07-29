/**
 * Caijiajia confidential
 *
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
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
public class AppChannel {

	private Long id;
	private String tdid;
	private String appName;
	private String spreadUrl;
	private String spreadName;
	private String channelPackageId;
	private Date activatedAt;
	private Date clickTime;
	private Date createdAt;

	public AppChannel() {

	}

	public AppChannel(String tdid, String appName, String spreadUrl, String spreadName, String channelPackageId, Date activatedAt) {
		this.tdid = tdid;
		this.appName = appName;
		this.spreadUrl = spreadUrl;
		this.spreadName = spreadName;
		this.channelPackageId = channelPackageId;
		this.activatedAt = activatedAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTdid() {
		return tdid;
	}

	public void setTdid(String tdid) {
		this.tdid = tdid;
	}

	public String getAppName() {
		return appName;
	}

	public void setAppName(String appName) {
		this.appName = appName;
	}

	public String getSpreadUrl() {
		return spreadUrl;
	}

	public void setSpreadUrl(String spreadUrl) {
		this.spreadUrl = spreadUrl;
	}

	public String getSpreadName() {
		return spreadName;
	}

	public void setSpreadName(String spreadName) {
		this.spreadName = spreadName;
	}

	public String getChannelPackageId() {
		return channelPackageId;
	}

	public void setChannelPackageId(String channelPackageId) {
		this.channelPackageId = channelPackageId;
	}

	public Date getActivatedAt() {
		return activatedAt;
	}

	public void setActivatedAt(Date activatedAt) {
		this.activatedAt = activatedAt;
	}

	public Date getClickTime() {
		return clickTime;
	}

	public void setClickTime(Date clickTime) {
		this.clickTime = clickTime;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

}
