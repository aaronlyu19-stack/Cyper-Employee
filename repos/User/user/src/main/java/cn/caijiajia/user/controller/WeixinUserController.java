/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.controller;


import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.*;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.domain.WeixinUser;
import cn.caijiajia.user.form.BindWeixinForm;
import cn.caijiajia.user.form.WeixinLoginAndBindForm;
import cn.caijiajia.user.form.WeixinRegisterAndBindForm;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.service.WeixinUserService;
import cn.caijiajia.user.utils.DataSourceUtil;
import cn.caijiajia.wxgateway.feignclient.WxgatewayFeignClient;
import cn.caijiajia.wxgateway.feignclient.resp.InternalAppResp;
import cn.caijiajia.wxgateway.feignclient.resp.UserInfoResp;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.GeneralSecurityException;
import java.util.*;

/**
 * 微信公众号相关
 * @author Elliott
 */
@RestController
@RequestMapping("/weixin")
@Slf4j
public class WeixinUserController {

    @Autowired
    private Configs configs;

    @Autowired
    private WeixinUserService weixinUserService;

    @Autowired
    private UserService userService;

    @Autowired
    private WxgatewayFeignClient wxgatewayFeignClient;

    /**
     * 微信账号绑定到帐户
     *
     * @param bindWeixinForm
     * @return
     */
    @Deprecated
    @RequestMapping(value = "/bind", method = RequestMethod.POST)
    // 无调用量
    public Map<String, Object> bind(@Valid @RequestBody BindWeixinForm bindWeixinForm) throws GeneralSecurityException {

        return weixinUserService
                .bind(bindWeixinForm.getAppId(), bindWeixinForm.getOpenId(), bindWeixinForm.getUnionId(), bindWeixinForm
                        .getC(), bindWeixinForm.getToken());
    }

    /**
     * 还呗app端绑定微信
     *
     * @param code
     * @return
     * @author zhangjiwei
     * @date 20180903
     */
    @RequestMapping(value = "/bindForhb", method = RequestMethod.GET)
    public Map<String, Object> bindForhb(@RequestParam(value = "code") String code) {
        String uid = ParameterThreadLocal.getUid();
        String sessionId = ParameterThreadLocal.getSessionId();

        userService.verifySession(uid, sessionId);

        if (StringUtils.isBlank(code)) {
            throw new CjjClientException(GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_CODE,
                    GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_MESSAGE);
        }
        //根据r_c和os映射internalAppId
        String internalAppId = getInternalAppId();
        UserInfoResp userInfoResp = wxgatewayFeignClient.getUserInfo(internalAppId, code);

        Map<String, String> map = new HashMap();
        map.put("appId", userInfoResp.getAppId());
        map.put("openId", userInfoResp.getOpenId());
        map.put("unionId", userInfoResp.getUnionId());
        map.put("nickname", userInfoResp.getNickname());
        map.put("headimgurl", userInfoResp.getHeadimgurl());
        map.put("userInfo", userInfoResp.getUserInfo());

        return bindForhb(uid, map);
    }

    /**
     * 还呗app端绑定微信(为android定制)
     *
     * @param map
     * @return
     * @author zhangjiwei
     * @date 20180903
     */
    @RequestMapping(value = "/bindForhb", method = RequestMethod.POST)
    public Map<String, Object> bindForhb(@RequestBody Map<String, String> map) {
        String uid = ParameterThreadLocal.getUid();
        String sessionId = ParameterThreadLocal.getSessionId();

        userService.verifySession(uid, sessionId);
        //根据r_c和os映射internalAppId
        String internalAppId = getInternalAppId();
        // 去wxgateway，拿一下appid，仅仅为了验证一下客户端传的对不对？
        InternalAppResp resp = wxgatewayFeignClient.getInternalApp(internalAppId);
        String appId = map.get("appId");
        if (StringUtils.isNotEmpty(appId) && !appId.equals(resp.getAppId())){
            throw new CjjClientException(GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_CODE,
                    GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_MESSAGE);
        }
        map.put("appId", resp.getAppId());

        return bindForhb(uid, map);
    }

    /**
    * @author Fcb
    * @date 2019-09-20
    * @return java.lang.String
    * @description 根据r_c和os获取internalAppId
    */
    private String getInternalAppId(){
        //根据r_c映射internalAppId
        Map<String, String> internalAppIdMap = configs.getInternalAppIdMap();
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        //区分ios和安卓
        String os = ParameterThreadLocal.getOs();
        String internalAppId = internalAppIdMap.get(requestChannel + "_" + os);
        if (StringUtils.isEmpty(internalAppId)) {
            internalAppId = internalAppIdMap.get("default");
        }
        return internalAppId;
    }


    private Map<String, Object> bindForhb(String uid, Map<String, String> map) {
        String openId = map.get("openId");
        String unionId = map.get("unionId");
        String appId = map.get("appId");
        String nickname = map.get("nickname");
        String userInfo = map.get("userInfo");

        if (StringUtils.isBlank(openId) || StringUtils.isBlank(unionId) || StringUtils.isBlank(appId) || StringUtils
                .isBlank(nickname)) {
            throw new CjjClientException(GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_CODE,
                    GlobalErrorResponseConstants.INTERNAL_CALL_ERROR_MESSAGE);
        }
        WeixinUser weixinUser = new WeixinUser();
        weixinUser.setBindAt(new Date());
        weixinUser.setBindFrom(appId);
        weixinUser.setNickname(nickname);
        weixinUser.setOpenId(openId);
        weixinUser.setUid(uid);
        weixinUser.setUnionId(unionId);
        weixinUser.setUserInfo(userInfo);
        weixinUser.setBindStatus(Meta.BindStatus.BIND.getCode());

        weixinUserService.bindWeixin(weixinUser, true); // hb调起的，调用量134


        Map<String, Object> ret = new HashMap<>();
        ret.put("result", 0);

        return ret;
    }

    // 已注册用户通过「手机号、密码」证明身份后绑定
    @RequestMapping(value = "/login-and-bind", method = RequestMethod.POST)
    // 调用量少，日调用量26
    public SessionResp loginAndBind(@RequestBody WeixinLoginAndBindForm form) {
        form.validate();
        return weixinUserService.loginAndBind(form);
    }

    // 未注册用户通过「手机号、验证码、密码」注册，然后绑定
    @RequestMapping(value = "/register-and-bind", method = RequestMethod.POST)
    // 调用量很少，日调用量42
    public SessionResp registerAndBind(@RequestBody WeixinRegisterAndBindForm form) {
        form.validate();
        return weixinUserService.registerAndBind(form);
    }

    /**
     * 添加或保存用户
     *
     * @param weixinUser
     * @return
     */
    @RequestMapping(value = "/users", method = RequestMethod.POST)
    public void postWeixinUser(@RequestBody WeixinUser weixinUser) {
        if (weixinUser == null || StringUtils.isBlank(weixinUser.getBindFrom()) || StringUtils
                .isBlank(weixinUser.getOpenId())) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "openId and bindFrom cannot be blank.");
        }
        DataSourceUtil.setDataSourceByUserId(weixinUser.getUid());
        weixinUserService.saveOrUpdate(weixinUser);
    }

    /**
     * 根据unionId获取session。
     *
     * @param params params 里包含 unionId
     * @return
     */
    @RequestMapping(value = "/getSession", method = RequestMethod.POST)
    public Map<String, Object> getSession(@RequestBody Map<String, String> params) {
        String unionId = (String) params.get("unionId");

        if (StringUtils.isBlank(unionId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "unionId cannot be blank.");
        }

        return weixinUserService.getSession(unionId);
    }

    /**
     * 触达获取openid
     * @param params params
     * @return return
     */
    @RequestMapping(value = "/getOpenId", method = RequestMethod.POST)
    public Map<String, Object> getOpenId(@RequestBody Map<String, String> params) {
        String uid = (String) params.get("uid");
        String appId = (String) params.get("appId"); // 公众号 app_id
        String unionId = (String) params.get("unionId");

        if (StringUtils.isBlank(appId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "appId cannot be blank.");
        }

        if (StringUtils.isBlank(uid) && StringUtils.isBlank(unionId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "appId and unionId cannot all be blank.");
        }

        if (StringUtils.isNotBlank(uid)) {
            DataSourceUtil.setDataSourceByUserId(uid);
            return weixinUserService.getOpenId(uid, appId);
        } else if (StringUtils.isNotBlank(unionId)) {
            return weixinUserService.getOpenIdByUnionIdAndAppId(unionId, appId);
        } else {
            return Maps.newHashMap();
        }

    }

    @RequestMapping(value = "/getUserInfoByOpenId", method = RequestMethod.GET)
    public Map<String, Object> getUserInfoByOpenId(@RequestParam String openId) {

        return weixinUserService.getUserInfoByOpenId(openId);
    }

    @RequestMapping(value = "/isBindHbPublicAccount", method = RequestMethod.GET)
    public IsBindHbPublicAccountResp isBindHbPublicAccount(@RequestParam(value = "uid") String uid) {
        DataSourceUtil.setDataSourceByUserId(uid);
        IsBindHbPublicAccountResp ret = new IsBindHbPublicAccountResp();

        List<Map<String, String>> bindFollowList = weixinUserService.getBindFollowFromByUid(uid);

        if (CollectionUtils.isEmpty(bindFollowList)) {
            return ret;
        }

        InternalAppResp resp = wxgatewayFeignClient.getInternalApp(configs.getHbPublicAccountWeixinId());
        String appId = resp.getAppId();
        for (Map<String, String> map : bindFollowList) {
            if (map != null && StringUtils.equals(map.get("bindFrom"), appId)) {
                ret.setBind(true);

                if (StringUtils.equals(map.get("status"), "FOLLOWING")) {
                    ret.setFollow(true);
                }

            }
        }

        return ret;
    }

    @RequestMapping(value = "/isBindHb", method = RequestMethod.GET)
    public IsBindHbResp isBindHb(@RequestParam(value = "uid") String uid) {
        IsBindHbResp ret = new IsBindHbResp();
        ret.setBind(weixinUserService.checkHbWeixinBind(uid));
        return ret;
    }

    @RequestMapping(value = "/isFollow", method = RequestMethod.GET)
    public IsFollowResp isFollow(@RequestParam(value = "uid") String uid) {
        IsFollowResp ret = new IsFollowResp();
        InternalAppResp resp = wxgatewayFeignClient.getInternalApp(configs.getHbPublicAccountWeixinId());
        String appId = resp.getAppId();
        ret.setFollow(weixinUserService.isFollowHb(uid, appId));
        return ret;
    }

    /**
     * 根据unionId获取uid
     *
     * @param unionId
     * @return
     */
    @RequestMapping(value = "/getUidByUnionId", method = RequestMethod.GET)
    public String getUidByUnionId(@RequestParam String unionId) {
        if (StringUtils.isBlank(unionId)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "unionId cannot be blank.");
        }
        return weixinUserService.getUidByUnionId(unionId);
    }

    /**
    * @author Fcb
    * @date 2019-09-06
    * @params [uid]
    * @return java.lang.String
    * @description
    */
    @RequestMapping(value = "/unbind", method = RequestMethod.GET)
    public UnbindWxResp unBindWx(@RequestParam String uid) {
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "uid cannot be blank.");
        }
        return weixinUserService.unbindWx(uid);
    }

    @RequestMapping(value = "/getOpenidByUid", method = RequestMethod.GET)
    public List<String> getOpenidByUid(@RequestParam String uid) {
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "uid cannot be blank.");
        }
        List<String> weixinUsers =  weixinUserService.getOpenidByUid(uid);
        return CollectionUtils.isEmpty(weixinUsers) ? Collections.emptyList() : weixinUsers;
    }

    @GetMapping(value = "/getFollowInfoByOpenidAndAppId")
    public Boolean getFollowInfoByOpenidAndAppId(@RequestParam("openId") String openId,@RequestParam("appId")String appId){
        return weixinUserService.getFollowInfoByOpenidAndAppId(openId, appId);
    }

    /**
     * 删除微信绑定信息（微信解绑功能迁移到userauth，内部调用接口）
     * @param uid uid
     * @return return
     */
    @PostMapping("/delWechatData")
    public int delWechatData(@RequestParam("uid") String uid){
        return weixinUserService.delWechatData(uid);
    }

}
