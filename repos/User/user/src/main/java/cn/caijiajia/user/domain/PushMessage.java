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

import java.util.List;

/**
 * @author Elliott
 *
 */
public class PushMessage {

	private String appName;
	private String msgTitle;
	private String content;
	private String itemMeta;
	private String type;
	private String uid;
	private String viewUrl;
	private String jumpUrl = "m";
    private List<String> uids;
    private List<String> mobiles;

    public PushMessage(){
    }
	
	public PushMessage(String msgTitle, String content, String itemMeta, String type, String uid, String viewUrl) {
    	this.msgTitle = msgTitle;
		this.content = content;
		this.itemMeta = itemMeta;
		this.type = type;
		this.uid = uid;
		this.viewUrl = viewUrl;
	}

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

	public String getMsgTitle() {
		return msgTitle;
	}

	public void setMsgTitle(String msgTitle) {
		this.msgTitle = msgTitle;
	}

	public String getContent() {
		return content;
	}
	
	public void setContent(String content) {
		this.content = content;
	}
	
	public String getItemMeta() {
		return itemMeta;
	}

	public void setItemMeta(String itemMeta) {
		this.itemMeta = itemMeta;
	}

	public String getType() {
		return type;
	}
	
	public void setType(String type) {
		this.type = type;
	}
	
	public String getUid() {
		return uid;
	}
	
	public void setUid(String uid) {
		this.uid = uid;
	}
	
	public String getViewUrl() {
		return viewUrl;
	}
	
	public void setViewUrl(String viewUrl) {
		this.viewUrl = viewUrl;
	}
	
	public String getJumpUrl() {
		return jumpUrl;
	}

    public void setJumpUrl(String jumpUrl) {
        this.jumpUrl = jumpUrl;
    }

    public List<String> getUids() {
        return uids;
    }

    public void setUids(List<String> uids) {
        this.uids = uids;
    }

    public List<String> getMobiles() {
        return mobiles;
    }

    public void setMobiles(List<String> mobiles) {
        this.mobiles = mobiles;
    }
}
