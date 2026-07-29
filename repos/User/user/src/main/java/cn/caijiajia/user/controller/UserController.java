/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.controller;


import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.jasmine.RateLimiterClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.audit.log.annotation.SendAuditLog;
import cn.caijiajia.user.audit.log.constants.EventType;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.req.*;
import cn.caijiajia.user.common.resp.*;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.UserFirstLoginRecord;
import cn.caijiajia.user.domain.UserLoginRecord;
import cn.caijiajia.user.common.resp.UserV2;
import cn.caijiajia.user.form.AuthorizeDeviceForm;
import cn.caijiajia.user.form.CipherTextForm;
import cn.caijiajia.user.form.UserProfileForm;
import cn.caijiajia.user.service.FirstLoginService;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.service.WeixinUserService;
import cn.caijiajia.user.utils.DataSourceUtil;
import cn.caijiajia.user.utils.MobileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.GeneralSecurityException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author Elliott
 */
@RestController
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Autowired
    private Configs configs;

    @Autowired
    private FirstLoginService firstLoginService;

    @Autowired
    private WeixinUserService weixinUserService;


    @GetMapping("/setUnionLoginPwd/{uid}")
    public void setUnionLoginPassword(@PathVariable("uid") String uid) {
        userService.setUnionLoginPasswordByUid(uid);
    }

    /**
     * 设置登录密码
     *
     * @param cipherTextForm
     * @return
     */
    // 无调用量
    @RequestMapping(value = "/setLoginPwd", method = RequestMethod.POST)
    public Map<String, Object> userOperSetLoginPwd(@Valid @RequestBody CipherTextForm cipherTextForm) {
        DataSourceUtil.setDataSourceByUserId(cipherTextForm.getUid());
        return userService
                .setLoginPwd(cipherTextForm.getC(), cipherTextForm.getToken(), cipherTextForm.getCjjId(), cipherTextForm
                        .getTdId(), cipherTextForm.getDeviceInfo(), cipherTextForm.getInviteCode());
    }

    /**
     * 修改登陆密码
     *
     * @param cipherTextForm
     */
    @RequestMapping(value = "/modifyLoginPwd", method = RequestMethod.POST)
    @SendAuditLog(eventType = EventType.UPDATE_LOGIN_PWD)
    public void userOperModifyLoginPwd(@Valid @RequestBody CipherTextForm cipherTextForm) {
        DataSourceUtil.setDataSourceByUserId(cipherTextForm.getUid());
        userService.modifyLoginPwd(cipherTextForm.getC(), cipherTextForm.getToken());
    }

    /**
     * 更新用户个人信息
     *
     * @param userProfileForm
     */
    @RequestMapping(value = "/users/{uid}", method = RequestMethod.PUT)
    public void userOperPutUserProfile(@Valid @RequestBody UserProfileForm userProfileForm) {
        DataSourceUtil.setDataSourceByUserId(userProfileForm.getUid());
        userService.updateUserProfile(userProfileForm.getUid(), userProfileForm.getNickname(),
                userProfileForm.getSignature(), userProfileForm.getAvatar(),
                userProfileForm.getBrPaySetFlag(), userProfileForm.getEmail(),userProfileForm.getBiometricType());
    }


    /**
     * 前置系统调用personas更新进件表中的邮箱时，personas要将邮箱同步到user系统。
     * 此接口专门用给personas同步邮箱用的，不能在这个接口中再调personas更新邮箱。
     * 避免循环调用。
     */
    @PostMapping("/updateUserEmail")
    public void updateUserEmail(@Valid @RequestBody UserProfileForm userProfileForm) {
        userService.updateEmail(userProfileForm);
    }


    @GetMapping("/getWeixinNickNameByUid")
    public WeixinNickNameResp getWeixinNickNameByUid(@RequestParam String uid) {
        return weixinUserService.getWeixinNickNameByUid(uid);
    }


    @GetMapping("/getAvatars")
    public CandidateAvatarList getCandidateAvatarList(){
        List<Map<String, String>> list = configs.getCandidateAvatarList();
        CandidateAvatarList candidateAvatarList = new CandidateAvatarList();
        candidateAvatarList.setAvatarList(list);
        return candidateAvatarList;
    }


    /**
     * 更新用户个人信息
     *
     * @param userProfileForm
     */
    @RequestMapping(value = "/users/{uid}/internal", method = RequestMethod.PUT)
    public void userOperPutUserProfileInternal(@Valid @RequestBody UserProfileForm userProfileForm) {
        DataSourceUtil.setDataSourceByUserId(userProfileForm.getUid());
        userService.updateUserProfileNoToken(userProfileForm.getUid(), userProfileForm.getNickname(),
                userProfileForm.getSignature(), userProfileForm.getAvatar());
    }

    /**
     * 获取用户基本信息
     *
     * @return
     */
    @RequestMapping(value = "/users/{uid}", method = RequestMethod.GET)
    public Map<String, Object> getUserBasic(@PathVariable String uid, @RequestParam("userToken") String userToken) {
        DataSourceUtil.setDataSourceByUserId(uid);
        return userService.getUserBasic(uid, userToken);
    }

    /**
     * 校验session并获取用户信息
     *
     * @param sessionForm
     */
    @RequestMapping(value = "/getUserInfoWithSessionVerified", method = RequestMethod.POST)
    public UserVo getUserInfoWithSessionVerified(@Valid @RequestBody VerifySessionReq sessionForm) {
        DataSourceUtil.setDataSourceByUserId(sessionForm.getUid());
        UserVo userInfo = userService.getUserInfo(sessionForm.getUid(), sessionForm.getSessionId());
        if (userInfo != null) {
            userInfo.setMobile(MobileUtil.mobileRemoveSuffix(userInfo.getMobile()));
        }
        return userInfo;
    }

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param uid
     */
    @RequestMapping(value = "/getUserInfo", method = RequestMethod.GET)
    public UserVo getUserInfo(@RequestParam("uid") String uid) {
        DataSourceUtil.setDataSourceByUserId(uid);
        UserVo userInfo = userService.getUserInfo(uid);
        if (userInfo != null) {
            userInfo.setMobile(MobileUtil.mobileRemoveSuffix(userInfo.getMobile()));
        }
        return userInfo;
    }

    /**
     * 获取用户信息，仅供内部调用（用户不存在返回null）
     *
     * @param uid uid
     * @return 用户信息
     */
    @RequestMapping(value = "/getUserInfoV2", method = RequestMethod.GET)
    public UserVo getUserInfoV2(@RequestParam("uid") String uid) {
        UserVo userInfo = userService.getUserInfoV2(uid);
        if (userInfo != null) {
            userInfo.setMobile(MobileUtil.mobileRemoveSuffix(userInfo.getMobile()));
        }
        return userInfo;
    }

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param mobile
     */
    @RequestMapping(value = "/getUserInfoByMobile", method = RequestMethod.GET)
    public UserVo getUserInfoByMobile(@RequestParam("mobile") String mobile) {
        DataSourceUtil.setDataSourceByEnterprise(ParameterThreadLocal.getEnterprise());
        return userService.getUserInfoByMobile(mobile);
    }

    /**
     * 获取用户信息，仅供内部调用
     *
     * @param mobile
     */
    @RequestMapping(value = "/getUserInfoByMobileWithAllStatus", method = RequestMethod.GET)
    public UserVo getUserInfoByMobileWithAllStatus(@RequestParam("mobile") String mobile) {
        DataSourceUtil.setDataSourceByEnterprise(ParameterThreadLocal.getEnterprise());
        return userService.getUserInfoByMobileWithAllStatus(mobile);
    }

    /**
     * 根据手机号获取 uids，内部调用
     *
     * @param mobiles
     * @return
     */
    @RequestMapping(value = "/queryUidsByMobiles", method = RequestMethod.POST)
    public List<String> getUidsByMobiles(@RequestBody List<String> mobiles) {
        DataSourceUtil.setDataSourceByEnterprise(ParameterThreadLocal.getEnterprise());
        return userService.getUidsByMobiles(mobiles);
    }

    /**
     * 根据手机号获取下一步动作
     *
     * @return
     */
    @RequestMapping(value = "/mobileNext", method = RequestMethod.POST)
    public Object mobileNext(@Valid @RequestBody MobileNextReq req) {
        boolean acquire = rateLimiterClient.acquire("mobileNext");
        if (acquire) {
            return userService.mobileNext(req.getBizType(), req.getMobile(), req.getOtp());
        } else {
            if (configs.getLimitJson().containsKey("mobileNext")) {
                throw new CjjClientException(ErrorCodes.ERR_ENTRANCE_LIMITS, (String) configs.getLimitJson()
                        .get("mobileNext"),
                        (String) configs.getLimitJson().get("mobileNext"));
            } else {
                return null;
            }
        }
    }

    /**
     * 设置修改登录密码 with OTP
     *
     * @param req
     * @return
     * @throws GeneralSecurityException
     */
    @RequestMapping(value = "/setLoginPwdWithOTP", method = RequestMethod.POST)
    @SendAuditLog(eventType = EventType.REGISTER)
    //无调用量
    public UserVo setLoginPwdWithOTP(@Valid @RequestBody SetLoginPwdWithOTPReq req) throws GeneralSecurityException {
        UserVo userVo = userService
                .setLoginPwdWithOTP(req.getMobile(), req.getCipherLoginPwd(), req.getKeyVersion(), req.getDeviceInfo(),
                        req.getTdId(), req.getOtp(), req.getAutoLogin(), req.getInviteCode(), req.getTraceBo());
        if (userVo != null) {
            userVo.setMobile(MobileUtil.mobileRemoveSuffix(userVo.getMobile()));
        }
        return userVo;
    }

    /**
     * 验证身份信息
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/verifyId", method = RequestMethod.POST)
    public VerifyIdResp verifyId(@Valid @RequestBody VerifyIdReq req) {
        return userService.verifyId(req.getCertificateNo(), req.getRealName(), req.getMobile());
    }

    /**
     * 校验授信设备
     *
     * @param deviceForm
     * @return
     */
    @RequestMapping(value = "/verifyDevice", method = RequestMethod.POST)
    public Boolean verifyDevice(@Valid @RequestBody AuthorizeDeviceForm deviceForm) {
        return userService.verifyDeviceByMobile(deviceForm.getMobile(), deviceForm.getDeviceInfo());
    }

    /**
     * 校验授信设备,风管输入项需求
     */
    @RequestMapping(value = "/verifyDeviceInternal", method = RequestMethod.GET)
    public String verifyDeviceInternal(@RequestParam("uid") String uid, @RequestParam("cjjId") String cjjId) {
        return userService.verifyDeviceByUid(uid, cjjId);
    }

    /**
     * 删除授信设备记录
     *
     * @param deviceForm
     * @return
     */
    @RequestMapping(value = "/deleteDevice", method = RequestMethod.POST)
    public void deleteVerifiedDevice(@Valid @RequestBody AuthorizeDeviceForm deviceForm) {
        userService.deleteVerifiedDevice(deviceForm.getMobile(), deviceForm.getDeviceInfo());
    }

    /**
     * 开放式登录/注册NO_PASSWORD用户
     *
     * @param mobile
     * @return
     * @throws GeneralSecurityException
     */
    @RequestMapping(value = "/openLogin/{mobile}", method = RequestMethod.POST)
    // api渠道调用
    public UserVo openLogin(@PathVariable String mobile) throws GeneralSecurityException {
        return userService.openLoginWithLock(mobile);
    }

    @SendAuditLog(eventType = EventType.REGISTER)
    @RequestMapping(value = "/register/{mobile}", method = RequestMethod.POST)
    public UserVo register(@PathVariable String mobile, @RequestBody DeviceInfo deviceInfo) throws GeneralSecurityException {
        return userService.registerWithLock(mobile, deviceInfo, deviceInfo.getTraceBo());
    }

    /**
     * 更换手机号审核禁止用户加锁
     *
     * @param lockUserReq
     */
    @RequestMapping(value = "/user/lock", method = RequestMethod.POST)
    public void lockUserRegister(@RequestBody @Valid LockUserReq lockUserReq) {
        DataSourceUtil.setDataSourceByUserId(lockUserReq.getUid());
        userService.lockUserRegister(lockUserReq);
    }

    /**
     * 更换手机号审核用户注册解锁
     *
     * @param lockUserReq
     */
    @RequestMapping(value = "/user/unlock", method = RequestMethod.POST)
    public void unlockUserRegister(@RequestBody @Valid LockUserReq lockUserReq) {
        DataSourceUtil.setDataSourceByUserId(lockUserReq.getUid());
        userService.unlockUserRegister(lockUserReq);
    }


    /**
     * 保存用户设备可信任信息
     *
     * @param userAuthorizedDevicesReq
     */
    @RequestMapping(value = "/user/saveUserAuthorizedDevices", method = RequestMethod.POST)
    public void saveUserAuthorizedDevices(@Valid @RequestBody UserAuthorizedDevicesReq userAuthorizedDevicesReq) {
        DataSourceUtil.setDataSourceByUserId(userAuthorizedDevicesReq.getUid());
        userService
                .saveUserAuthorizedDevices(userAuthorizedDevicesReq.getUid(), userAuthorizedDevicesReq.getDeviceInfo());
    }

    /**
     * 根据mobile查询不同数据源下的所有uid
     *
     * @param mobile
     * @return
     */
    @RequestMapping(value = "/queryUidsByMobileFromDiffDs", method = RequestMethod.GET)
    public List<String> getUidsByMobileFromDiffDs(@RequestParam("mobile") String mobile) {
        return userService.getUidsByMobileFromDiffDs(mobile);
    }

    @RequestMapping(value = "/register/{mobile}/lock", method = RequestMethod.GET)
    public Boolean isUserLockRegister(@PathVariable("mobile") String mobile) {
        return userService.isUserLockRegister(mobile);
    }

    @RequestMapping(value = "/{uid}/login", method = RequestMethod.POST)
    public UserVo loginByUid(@PathVariable("uid") String uid, @RequestBody LoginByUidReq req) throws GeneralSecurityException {
        DeviceInfo deviceInfo = new DeviceInfo();
        BeanUtils.copyProperties(req, deviceInfo);
        return userService.loginByUid(uid, deviceInfo, req.getLoginType(), req.getTraceBo());
    }

    /**
     * 给饿了么h5用的，
     * 如果手机号未注册，就注册。
     * 并登录。
     * @param mobile
     * @param req
     * @return
     * @throws GeneralSecurityException
     */
    @RequestMapping(value = "/registAndLogin/{mobile}", method = RequestMethod.POST)
    public UserVo registAndLoginByMobile(@PathVariable("mobile") String mobile, @RequestBody LoginByUidReq req) throws GeneralSecurityException{
        DeviceInfo deviceInfo = new DeviceInfo();
        BeanUtils.copyProperties(req, deviceInfo);
        UserVo register = userService.registerWithLock(mobile, deviceInfo, req.getTraceBo());
        return userService.loginByUid(register.getUid(), deviceInfo, req.getLoginType(), req.getTraceBo());
    }

    /**
     * 是否有注销历史
     *
     * @param mobile 手机号
     */
    @RequestMapping(value = "/user/cancel/{mobile}", method = RequestMethod.GET)
    public boolean hasCancelHistory(@PathVariable("mobile") String mobile) {
        return userService.hasCancelHistory(mobile);
    }

    /**
     * 获取用户注销详情
     *
     * @param mobile 手机号
     */
    @GetMapping("/cancel/detail")
    public UserCancelDetailInfo getUserCancelDetail(@RequestParam(value = "mobile", required = false) String mobile, @RequestParam(value = "uid", required = false) String uid) {
        UserCancelDetailInfo userCancelDetail = userService.getUserCancelDetail(mobile, uid);
        if (userCancelDetail != null) {
            userCancelDetail.setHistoryMobile(MobileUtil.mobileRemoveSuffix(userCancelDetail.getHistoryMobile()));
            userCancelDetail.setNewMobile(MobileUtil.mobileRemoveSuffix(userCancelDetail.getNewMobile()));
            List<UserCancelResp> historyClosedUser = userCancelDetail.getHistoryClosedUser();
            if (historyClosedUser != null) {
                for (UserCancelResp userCancelResp : historyClosedUser) {
                    userCancelResp.setMobile(MobileUtil.mobileRemoveSuffix(userCancelResp.getMobile()));
                }
            }
        }
        return userCancelDetail;
    }
    /**
     * 手机号检查
     * @param mobile 手机号
     */
    @GetMapping("/mobileCheck/{mobile}")
    public void mobileCheck(@PathVariable("mobile") String mobile) {
        userService.mobileCheck(mobile);
    }
    /**
     * 是否是虚拟手机号
     *
     * @param mobile 手机号
     */
    @GetMapping("/isVirtualMobile/{mobile}")
    public boolean isVirtualMobile(@PathVariable("mobile") String mobile) {
        return userService.isVirtualMobile(mobile);
    }
    /**
     * 是否是虚拟手机号(为虚拟手机号时，抛出异常)
     *
     * @param mobile 手机号
     */
    @GetMapping("/isVirtualMobileWithException/{mobile}")
    public void isVirtualMobileWithException(@PathVariable("mobile") String mobile) {
        userService.isVirtualMobileWithException(mobile);
    }

    @GetMapping("/getFirstLoginChannel")
    public String getFirstLoginChannel(@RequestParam("uid") String uid) {
        return userService.getFirstLoginChannel(uid);
    }

    /**
     * 获取用户的首登时间
     * @param uid
     * @return
     */
    @GetMapping("/getFirstLoginDateByUid")
    public Date getFirstLoginDateByUid(@RequestParam("uid") String uid){
        return userService.getFirstLoginDateByUid(uid);
    }


    @PostMapping("/saveFirstLoginRecord")
    public void saveFirstLoginRecord(@RequestBody UserFirstLoginRecord userFirstLoginRecord){
        firstLoginService.saveFirstLoginRecord(userFirstLoginRecord);
    }
    /**
     * 用户最新使用登陆成功的设备cjjid和上次登录成功的设备是否一致
     * @return
     */
    // user_login_record 会删除历史数据，所以这个输入项不准确。
    @Deprecated
    @GetMapping("/queryLastestCjjIdIsSame/{uid}")
    public Integer queryLastestCjjIdIsSame(@PathVariable("uid") String uid) {
        return userService.queryLastestCjjIdIsSame(uid);
    }

    /**
     * 用户最新使用App登陆成功的设备cjjid和上次登录成功的设备是否一致
     * @return
     */
    // user_login_record 会删除历史数据，所以这个输入项不准确。
    @Deprecated
    @GetMapping("/queryLastestAppCjjIdIsSame/{uid}")
    public Integer queryLastestAppCjjIdIsSame(@PathVariable("uid") String uid) {
        return userService.queryLastestAppCjjIdIsSame(uid);
    }

    @GetMapping("/queryLastestAppUserLoginRecord")
    public List<UserLoginRecord> queryLastestAppUserLoginRecord(@RequestParam("uid") String uid){
        return userService.queryLastestAppUserLoginRecord(uid);
    }

    /**
     * 用户最新非还呗app的登录记录
     * @return
     */
    // user_login_record 会删除历史数据，所以这个输入项不准确。
    @Deprecated
    @GetMapping("/queryLastestNoAppRecord/{uid}")
    public UserLoginRecord queryLastestNoAppRecord(@PathVariable("uid") String uid){
        return userService.queryLastestNoAppRecord(uid);
    }

    /**
     * 当前uid使用的手机号对应已注销还呗uid个数（反欺诈输入项）
     */
    @GetMapping("/cancelledUserCountByPhoneNumber")
    public Integer cancelledUserCountByPhoneNumber(@RequestParam("uid") String uid) {
        return userService.userCountByPhoneNumber(uid).getClosedCount();
    }

    /**
     * 当前uid使用的手机号对应未注销还呗uid个数（反欺诈输入项）
     */
    @GetMapping("/activeUserCountByPhoneNumber")
    public Integer activeUserCountByPhoneNumber(@RequestParam("uid") String uid) {
        return userService.userCountByPhoneNumber(uid).getNormalCount();
    }

    /**
     * 根据手机号查询所有用户信息
     * @param mobile 手机号
     * @return 响应
     */
    @GetMapping("/getALLUserByMobileLike")
    public List<UserV2> getALLUserByMobileLike(@RequestParam("mobile") String mobile){
        return userService.getALLUserByMobileLike(mobile);
    }

    /**
     * 二次放号，释放手机号
     *
     * @param releaseMobileReq 要释放手机号的uid
     * @return 响应
     */
    @PostMapping("/releaseMobile")
    public UserResponseData<Object> releaseMobile(@RequestBody @Valid ReleaseMobileReq releaseMobileReq) {
        try {
            userService.releaseMobile(releaseMobileReq.getUid());
            return UserResponseData.success();
        } catch (CjjException e) {
            log.info("请求失败", e);
            return UserResponseData.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("系统异常", e);
            return UserResponseData.fail(500, "系统异常");
        }
    }


    /**
     * 用户注销接口
     * @param closeReq 注销请求
     */
    @PostMapping("/closeUser")
    public void closeUser(@RequestBody @Valid CloseReq closeReq){
        userService.closeUser(closeReq);
    }


}
