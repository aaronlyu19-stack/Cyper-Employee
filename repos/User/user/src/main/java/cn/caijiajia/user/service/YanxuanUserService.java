/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.configuration.Configs;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.URIBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URISyntaxException;
import java.util.Map;

/**
 * @author Elliott
 *
 */
@Service
public class YanxuanUserService {
	
	@Value("${yanxuan.url.cps}")
	private String yanxuanCpsUrl;

	@Value("${yanxuan.unionid}")
	private String yanxuanUnionId;

	@Value("${yanxuan.key}")
	private String yanxuanKey;
	
	@Autowired
	private UserService userService;

	@Autowired
	private Configs configs;
	/**
	 * 构建严选 CPS 登录 url
	 * @param nextUrl
	 * @return
	 * @throws URISyntaxException 
	 */
	public String constructYanxuanCpsLoginUrl(String nextUrl) throws URISyntaxException {
		
		String uid = ParameterThreadLocal.getUid();		
		Map<String, Object> user = userService.getUserBasic(uid, ParameterThreadLocal.getToken());
		
		URIBuilder uriBuilder = new URIBuilder(yanxuanCpsUrl);
		uriBuilder.addParameter("unionid", yanxuanUnionId);
		Object nickname = user.get("nickname");
		uriBuilder.addParameter("username", configs.getChannelNameMap().getOrDefault(ParameterThreadLocal.getRequestChannel(), "还呗") + "-" + (
				(nickname != null && StringUtils.isNotBlank(nickname.toString())) ? nickname.toString() : uid
		));
		uriBuilder.addParameter("uid", uid);
		uriBuilder.addParameter("hash", DigestUtils.md5Hex(yanxuanUnionId + yanxuanKey + uid));
		if (StringUtils.isNotBlank(nextUrl)) {
			uriBuilder.addParameter("target", nextUrl);
		}
		
		return uriBuilder.build().toString().replace("+", "%20"); // 对空格的 urlencode，%20 比 + 更标准化
	}
}
