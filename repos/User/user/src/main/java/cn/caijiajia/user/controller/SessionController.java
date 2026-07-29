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

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.audit.log.annotation.SendAuditLog;
import cn.caijiajia.user.audit.log.constants.EventType;
import cn.caijiajia.user.common.req.InnerLoginReq;
import cn.caijiajia.user.common.req.RefreshSessionReq;
import cn.caijiajia.user.common.req.RefreshSessionUpdateTimeReq;
import cn.caijiajia.user.common.req.VerifySessionReq;
import cn.caijiajia.user.common.resp.SessionResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.form.CipherTextForm;
import cn.caijiajia.user.form.TrustedLoginForm;
import cn.caijiajia.user.form.UidChannelForm;
import cn.caijiajia.user.form.UidForm;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.utils.DataSourceUtil;
import cn.caijiajia.user.utils.MobileUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Date;

/**
 * @author Elliott
 *
 */
@RestController
public class SessionController {

	@Autowired
	private UserService userService;

	@Autowired
	private SwitchConfig switchConfig;

	/**
	 * 登录
	 *
	 * @param cipherTextForm
	 * @return
	 * @throws GeneralSecurityException
	 */
	@SendAuditLog(eventType = EventType.LOGIN)
	@RequestMapping(value = "/login", method = RequestMethod.POST)
	public UserVo userOperLogin(@Valid @RequestBody CipherTextForm cipherTextForm) throws GeneralSecurityException {
		DataSourceUtil.setDataSourceByUserId(cipherTextForm.getUid());
		UserVo login = userService.login(cipherTextForm.getC(), cipherTextForm.getToken(), cipherTextForm.getDeviceInfo(), cipherTextForm.getTraceBo());
		if (login != null) {
			login.setMobile(MobileUtil.mobileRemoveSuffix(login.getMobile()));
		}
		return login;
	}

	/**
	 * 登录，供新设备验证成功后内部调用
	 *
	 * @return
	 * @throws GeneralSecurityException
	 */
	@RequestMapping(value = "/inner/login", method = RequestMethod.POST)
	public UserVo userInnerLogin(@Valid @RequestBody InnerLoginReq innerLoginForm) throws GeneralSecurityException {
		UserVo userVo = userService.innerLogin(innerLoginForm.getMobile(), innerLoginForm.getSessionId(), innerLoginForm.getDeviceInfo(), innerLoginForm.getTraceBo());
		if (userVo != null) {
			userVo.setMobile(MobileUtil.mobileRemoveSuffix(userVo.getMobile()));
		}
		return userVo;
	}

	/**
	 * 登出
	 * 用户主动退出
	 * @param uidForm
	 */
	@SendAuditLog(eventType = EventType.LOGOUT)
	@RequestMapping(value = "/logout", method = RequestMethod.POST)
	public void userOperLogout(@Valid @RequestBody UidForm uidForm) {
		DataSourceUtil.setDataSourceByUserId(uidForm.getUid());
		userService.logout(uidForm.getUid());
	}

	/**
	 * 根据uid、渠道退出登录
	 * 经营计划强制退出
	 */
	@RequestMapping(value = "/logoutByChannel", method = RequestMethod.POST)
	public void logoutByChannel(@Valid @RequestBody UidChannelForm uidChannelForm) {
		DataSourceUtil.setDataSourceByUserId(uidChannelForm.getUid());
		// 渠道为空全部退出登录
		if(StringUtils.isBlank(uidChannelForm.getChannel())){
			userService.logoutAll(uidChannelForm.getUid());
		}else{
			userService.logout(uidChannelForm.getUid(), uidChannelForm.getChannel());
		}
	}

	/**
	 * 登出
	 *  无调用量
	 * @param uid
	 */
	@RequestMapping(value = "/api/logout/{uid}", method = RequestMethod.GET)
	public void userApiLogout(@PathVariable("uid") String uid) {
		DataSourceUtil.setDataSourceByUserId(uid);
		userService.logoutAll(uid);
	}

	/**
	 * 校验session
	 * 前端主动校验时调用 (comment by machoa at 2018/10/30)
	 *
	 * @param sessionForm
	 */
	@RequestMapping(value = "/verifySession", method = RequestMethod.POST)
	public void verifySession(@RequestBody VerifySessionReq sessionForm) {
		DataSourceUtil.setDataSourceByUserId(sessionForm.getUid());
		//校验uid和sessionid不能为空
		if(StringUtils.isBlank(sessionForm.getSessionId())
				|| StringUtils.isBlank(sessionForm.getUid())){
			if(switchConfig.getVerifySessionUidSessionidNotBlank() == 0){
				throw new CjjClientException(cn.caijiajia.framework.global.GlobalErrorResponseConstants.REQUEST_ERROR_CODE,
						cn.caijiajia.framework.global.GlobalErrorResponseConstants.REQUEST_ERROR_MESSAGE);
			}else{
				// 生产始终走这里
				throw new CjjClientException(cn.caijiajia.framework.global.GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE,
						cn.caijiajia.framework.global.GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
			}
		}
		userService.verifySession(sessionForm.getUid(), sessionForm.getSessionId());
	}
	/**
	 * 指纹／手势登录
	 *
	 * @throws GeneralSecurityException
	 * @throws IOException
	 */
	@RequestMapping(value = "/trustedLogin", method = RequestMethod.POST)
	@SendAuditLog(eventType = EventType.LOGIN)
	public UserVo trustedLogin(@RequestBody TrustedLoginForm request) throws GeneralSecurityException, IOException {
		UserVo userVo = userService.trustedLogin(request.getMobile(), request.getTrustToken(), request.getDeviceInfo(), request.getTraceBo());
		if (userVo != null) {
			userVo.setMobile(MobileUtil.mobileRemoveSuffix(userVo.getMobile()));
		}
		return userVo;
	}

    /**
     * 更新session的更新时间为当前时间，延长session过期时间
     * @param req
     */
    @RequestMapping(value = "/refreshSessionUpdateTime", method = RequestMethod.POST)
    public void refreshSessionUpdateTime(@Valid @RequestBody RefreshSessionUpdateTimeReq req) {
        DataSourceUtil.setDataSourceByUserId(req.getUid());
        userService.refreshSessionUpdateTime(req.getUid(), req.getAppName(), req.getSessionId());
    }

	/**
	 * 短session过期，根据长session重置。
	 * @param req
	 * @return
	 */
	@RequestMapping(value = "/refreshSession", method = RequestMethod.POST)
    public SessionResp refreshShortAndLongSessionByLongSession(@Valid @RequestBody RefreshSessionReq req){
		DataSourceUtil.setDataSourceByUserId(req.getUid());
		return userService.refreshShortAndLongSessionByLongSession(req);
	}

	/**
	 * 获取最新的session更新时间
	 */
	@RequestMapping(value = "/getLatestSessionUpdatedAt", method = RequestMethod.GET)
	public Date getLatestSessionUpdatedAt(@RequestParam("uid") String uid) {
		return userService.getLatestSessionUpdatedAtByUid(uid);
	}
}
