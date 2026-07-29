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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author Elliott
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppChannelAndBaseName {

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

	private String baseName;
}
