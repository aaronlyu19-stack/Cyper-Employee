/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.user.controller;

import cn.caijiajia.user.common.req.InternalVerifyVcodeReq;
import cn.caijiajia.user.common.req.VerifyVcodeReq;
import cn.caijiajia.user.common.resp.OTPResp;
import cn.caijiajia.user.common.resp.SessionResp;
import cn.caijiajia.user.common.resp.VcodeResp;
import cn.caijiajia.user.form.CipherTextForm;
import cn.caijiajia.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * @author Elliott
 *
 */
@RestController
public class VcodeController {
	
	@Autowired
	private UserService userService;
	
	/**
	 * 请求注册／密码更改重置等的验证动码 (GET, 该接口会逐渐不用)
	 * 
	 * @param mobile
	 * @param smsType
	 * @param type
	 * @return
	 */
	@RequestMapping(value = "/vcode/{type}", method = RequestMethod.GET)
	public VcodeResp requestVcodeV1Get(String mobile, String smsType, @PathVariable("type") String type) {

		return userService.requestVcode(mobile, type, smsType);
	}
	
	/**
	 * 请求注册／密码更改重置等的验证动码 (请求加密接口)
	 * 
	 * @param cipherTextForm
	 * @return
	 */
	@RequestMapping(value = "/v2/vcode/{type}", method = RequestMethod.POST)
	public VcodeResp requestVcodeV2(@Valid @RequestBody CipherTextForm cipherTextForm, @PathVariable("type") String type) {

		return userService.requestVcode(cipherTextForm, type);
	}
	
	/**
	 * 请求注册／密码更改重置等的验证动码 (POST)
	 * 
	 * @param params
	 * @param type
	 * @return
	 */
	@RequestMapping(value = "/vcode/{type}", method = RequestMethod.POST)
	public VcodeResp requestVcodeV1Post(@RequestBody Map<String, Object> params, @PathVariable("type") String type) {
		
		return userService.requestVcode((String) params.get("mobile"), type, (String) params.get("smsType"));
	}
	
	/**
	 * 验证动码
	 * @param req
	 * @return
	 * 		若校验失败，则是 CjjClientException，errorCode 为 6030
	 */
	@RequestMapping(value = "/verifyVcode", method = RequestMethod.POST)
	public OTPResp verifyVcode(@Valid @RequestBody VerifyVcodeReq req) {

		return userService.verifyVcode(req.getMobile(), req.getSeqNo(), req.getVcode());
	}
	
	@RequestMapping(value = "/internalVerifyVcode", method = RequestMethod.POST)
	// 无调用量
	public SessionResp verifyVcode(@Valid @RequestBody InternalVerifyVcodeReq req) {

		return userService.internalVerifyVcodeWithLock(req.getMobile(), req.getSeqNo(), req.getVcode(), req.isToCreateUser());
	}
	
}
