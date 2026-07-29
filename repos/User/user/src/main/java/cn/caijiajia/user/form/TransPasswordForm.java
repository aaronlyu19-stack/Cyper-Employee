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

import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

/**
 * @author gogogo
 *
 */
public class TransPasswordForm {

	@NotNull
	@Length(min = 36, max = 36, message = "uid长度必须为36位")
	private String uid;

	@NotNull
	private String cipherTransPwd;

	@NotNull
	private Integer skVersion;

	public Integer getSkVersion() {
		return skVersion;
	}

	public void setSkVersion(Integer skVersion) {
		this.skVersion = skVersion;
	}

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getCipherTransPwd() {
		return cipherTransPwd;
	}

	public void setCipherTransPwd(String cipherTransPwd) {
		this.cipherTransPwd = cipherTransPwd;
	}

}
