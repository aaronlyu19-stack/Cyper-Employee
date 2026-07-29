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

import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.common.req.TraceBo;
import lombok.Getter;
import org.hibernate.validator.constraints.Length;

/**
 * @author Elliott
 *
 */
public class CipherTextForm extends UidForm {
	
	private String c;
	
	private String token;
	
	private DeviceInfo deviceInfo;

	private TraceBo traceBo;

	public TraceBo getTraceBo() {
		return traceBo;
	}

	public void setTraceBo(TraceBo traceBo) {
		this.traceBo = traceBo;
	}

	@Length(max = 20, message = "invite code max length is 20")
	@Getter
	private String inviteCode;

	public String getC() {
		return c;
	}

	public void setC(String c) {
		this.c = c;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public DeviceInfo getDeviceInfo() {
		return deviceInfo;
	}

	public void setDeviceInfo(DeviceInfo deviceInfo) {
		this.deviceInfo = deviceInfo;
	}
	
}
