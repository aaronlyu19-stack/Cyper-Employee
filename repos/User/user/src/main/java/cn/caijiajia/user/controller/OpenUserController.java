/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.controller;

import cn.caijiajia.user.service.OpenUserService;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @author Elliott
 *
 */
@RestController
public class OpenUserController {
	
	@Autowired
	private OpenUserService openUserService;
	
	/**
	 * 查看给定的idfa是否存在
	 * @return
	 */
	@RequestMapping(value = "/check_idfa", method = RequestMethod.GET)
	public Map<String, String> checkIfIdfaExists(@RequestParam String idfa) {
		
		Map<String, String> result = Maps.newHashMap();
		
		boolean exists = openUserService.checkIfIdfaExists(idfa);
		result.put(idfa, exists ? "1" : "0");
		
		return result;
	}
	
	/**
	 * 传入MobileHashes列表，返回系统内已注册的部分
	 * @param params
	 * @return
	 */
	@RequestMapping(value = "/checkMobileHashes", method = RequestMethod.POST)
	public Map<String, List<String>> checkMobileHashes(@RequestBody Map<String, List<String>> params) {
		Map<String, List<String>> result = Maps.newHashMap();
		
		result.put("exists", openUserService.getExistMobileHashes(params.get("mobileHashes")));
		
		return result;
	}
	
	/**
	 * 传入Mobiles列表，返回系统内已注册并登陆过的部分
	 * @param params
	 * @return
	 */
	@RequestMapping(value = "/checkMobiles", method = RequestMethod.POST)
	public Map<String, List<String>> checkMobiles(@RequestBody Map<String, List<String>> params) {
		Map<String, List<String>> result = Maps.newHashMap();
		
		result.put("exists", openUserService.getExistActivatedMobiles(params.get("mobiles")));
		
		return result;
	}


	@RequestMapping(value = "/getUidByMobileHash", method = RequestMethod.GET)
	public String getUidByMobileHash(@RequestParam("mobileHash") String mobileHash) {
		return openUserService.getUidByMobileHash(mobileHash);
	}
	
}