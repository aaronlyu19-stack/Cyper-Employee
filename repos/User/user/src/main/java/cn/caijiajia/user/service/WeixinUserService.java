/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.*;
import cn.caijiajia.user.common.req.TraceBo;
import cn.caijiajia.user.common.resp.SessionResp;
import cn.caijiajia.user.common.resp.ThirdIdsGetResp;
import cn.caijiajia.user.common.resp.UnbindWxResp;
import cn.caijiajia.user.common.resp.WeixinNickNameResp;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserWeixinInfo;
import cn.caijiajia.user.domain.WeixinUser;
import cn.caijiajia.user.form.WeixinLoginAndBindForm;
import cn.caijiajia.user.form.WeixinRegisterAndBindForm;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.user.utils.DateUtil;
import cn.caijiajia.user.utils.MobileUtil;
import cn.caijiajia.user.utils.doubleWriter.DoubleReaderUtils;
import cn.caijiajia.wxgateway.feignclient.WxgatewayFeignClient;
import cn.caijiajia.wxgateway.feignclient.resp.InternalAppResp;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.GeneralSecurityException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Elliott
 */
@Slf4j
@Service
public class WeixinUserService {

    private static final String WEIXIN_FOLLOW = "follow";
    private static final String WEIXIN_UNFOLLOW = "unfollow";

    @Autowired
    private UserService userService;

    @Autowired
    private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

    @Autowired
    private UserEventsProducer eventsProducer;

    @Autowired
    private Configs configs;

    @Autowired
    private WxgatewayFeignClient wxgatewayFeignClient;

    @Autowired
    private ThirdIdsRecordProxyService thirdIdsRecordProxyService;

    @Autowired
    private WeixinUserLoginService weixinUserLoginService;
    @Autowired
    private UserDao userDao;
    @Autowired
    private SwitchConfig switchConfig;
    @Autowired
    private WeixinUserLoginThirdPartyService weixinUserLoginThirdPartyService;

    public WeixinNickNameResp getWeixinNickNameByUid(String uid) {
        List<WeixinNickNameResp.WeixinNickName> result = new ArrayList<>();

        // 公众号绑定表
        List<WeixinUser> weixinUsers = new ArrayList<>();
        // app登录绑定表。
        List<UserWeixinInfo> userWeixinInfos = new ArrayList<>();

        /*
         * 从third_party_platform_user表中，获取unionIds，
         * 然后根据unionIds，从微信绑定表、app登录绑定表中获取昵称。
         */
        List<ThirdIdsGetResp> weixin = thirdIdsRecordProxyService.getThirdPartyPlatformUserByUid("WEIXIN", uid);
        List<String> unionIds = weixin.stream().map(ThirdIdsGetResp::getUnionId).collect(Collectors.toList());
        if(!unionIds.isEmpty()){
            weixinUsers.addAll(thirdPartyUserGzhProxy.selectByUnionIds(unionIds));
            userWeixinInfos.addAll(
                DoubleReaderUtils.doubleReaderReturnListObject(
                        "WeixinUserService.getWeixinNickNameByUid"
                        , switchConfig.getUserThirdUserAppBindLoginCheck()
                        , ()->weixinUserLoginService.getUserWeixinInfosByUnionIds(unionIds)
                        , ()->weixinUserLoginThirdPartyService.getUserWeixinInfosByUnionIds(unionIds)
                        , "uid"
                        , Arrays.asList("uid"))
            );

        }
        // 根据uid获取
        weixinUsers.addAll(thirdPartyUserGzhProxy.selectByUid(uid));
        userWeixinInfos.addAll(
            DoubleReaderUtils.doubleReaderReturnListObject(
                    "WeixinUserService.getWeixinNickNameByUid"
                    , switchConfig.getUserThirdUserAppBindLoginCheck()
                    , ()->weixinUserLoginService.getUserWeixinInfosByUid(uid)
                    , ()->weixinUserLoginThirdPartyService.getUserWeixinInfosByUid(uid)
                    , "unionId"
                    , Arrays.asList("unionId"))
        );

        if (!weixinUsers.isEmpty()) {
            result.addAll(weixinUsers.stream()
                    // 过滤掉nickname为空的。
                    .filter(wu -> StringUtils.isNotBlank(wu.getNickname()))
                    .map(weixinUser -> {
                        WeixinNickNameResp.WeixinNickName weixinNickName = new WeixinNickNameResp.WeixinNickName();
                        weixinNickName.setNickName(weixinUser.getNickname());
                        weixinNickName.setCreatedAt(weixinUser.getCreatedAt());
                        return weixinNickName;
                    }).collect(Collectors.toList()));
        }

        if (!userWeixinInfos.isEmpty()) {
            result.addAll(userWeixinInfos.stream()
                    // 过滤掉nickname为空的。
                    .filter(uwi -> {
                        if (StringUtils.isBlank(uwi.getUserInfo())) {
                            return false;
                        }
                        String nickname = Optional.ofNullable(JSONPath.compile("nickname").eval(uwi.getUserInfo())).map(Object::toString).orElse(null);
                        if (StringUtils.isBlank(nickname)) {
                            return false;
                        }
                        return true;
                    }).map(userWeixinInfo -> {
                        WeixinNickNameResp.WeixinNickName weixinNickName = new WeixinNickNameResp.WeixinNickName();
                        weixinNickName.setNickName(Optional.ofNullable(JSONPath.compile("nickname").eval(userWeixinInfo.getUserInfo())).map(Object::toString).orElse(null));
                        weixinNickName.setCreatedAt(userWeixinInfo.getCreatedAt());
                        return weixinNickName;
                    }).collect(Collectors.toList()));
        }

        WeixinNickNameResp resp = new WeixinNickNameResp();
        resp.setList(result.stream().distinct().collect(Collectors.toList()));
        return resp;
    }

    /**
     * Binds openId/unionId to uid
     *
     * @param appId
     * @param openId
     * @param unionId
     * @param c
     * @param token
     * @return
     */
    @Deprecated
    // 无调用量
    public Map<String, Object> bind(String appId, String openId, String unionId, String c, String token) throws GeneralSecurityException {

        User user = userService.verifyLoginPwd(c, token);

        WeixinUser weixinUser = new WeixinUser();
        weixinUser.setOpenId(openId);
        weixinUser.setUid(user.getUid());
        weixinUser.setUnionId(unionId);
        weixinUser.setBindFrom(appId);
        weixinUser.setBindAt(new Date());
        weixinUser.setBindStatus(Meta.BindStatus.BIND.getCode());

        bindWeixin(weixinUser, false); // 无调用量

        Map<String, Object> result = Maps.newHashMap();
        result.put("uid", user.getUid());
        result.put("sessionId", userService.generateSessionId(user.getUid()));
        result.put("longSessionId", userService.generateLongSessionId(user.getUid(), null)); // 无调用量
        return result;
    }

    public void bindWeixin(WeixinUser weixinUser, boolean needUpdate) {
        // 用户是否绑定了当前公众号的其他微信用户。
        if (StringUtils.isNotBlank(weixinUser.getUid())) {
            int count = thirdPartyUserGzhProxy.countBindByUidAndBindFrom(weixinUser.getUid(), weixinUser.getBindFrom(), Meta.BindStatus.BIND.getCode());
            if (count > 0) {
                throw new CjjClientException(ErrorCodes.ERR_WECHAT_BIND, ErrorMsgs.ERR_WECHAT_BIND);
            }
        }

        // 兼容没有unionId的情况，数据库要求该字段不为空
        if (StringUtils.isBlank(weixinUser.getUnionId())) {
            weixinUser.setUnionId(UUID.randomUUID().toString());
        }

        // 用户是否绑定了这个公众号的任意一个微信用户。
        boolean alreadyBind = checkWeixinBind(weixinUser);

        // 保存或更新
        // 如果openid存在，则更新。
        // 如果appid+unionid存在，则更新。
        thirdPartyUserGzhProxy.save(weixinUser);  // hb调起的，调用量134
        /**
         * 2019-10-30
         * 用户先关注公众号会产生一条没有uid的weixinUser记录，后在app中绑定微信时，会将之前那条关注的记录的uid补充上去
         * 之前的逻辑是先发送消息再更新关注记录的uid，会导致经营平台收到消息时查询用户为未关注状态
         * 因此逻辑修改为先更新记录，再发送消息
        */
        if (needUpdate && !StringUtils.isBlank(weixinUser.getUid()) && !StringUtils.isBlank(weixinUser.getUnionId())) {
            // 1. 根据appid+unionid，将uid、bindAt更新上去。
            // 2. 将同unionid的其他公众号，也绑上这个uid。
            updateUidAndBindAt(weixinUser.getUid(), weixinUser.getUnionId(), weixinUser.getBindAt(), weixinUser.getBindFrom());
        }
        // 抛出微信绑定账号事件
        if (!alreadyBind) {
            eventsProducer.sendWeixinBindAccount(weixinUser.getUid(), weixinUser.getBindFrom(), weixinUser.getOpenId(),
                    weixinUser.getUnionId());
        }

    }

    // 调用量很少，日调用量68，来源 loanweb
    private SessionResp bind(String uid, String appId, String openId, String unionId, TraceBo traceBo) {
        // 用户是否绑定了当前公众号的其他微信用户。
        int count = thirdPartyUserGzhProxy.countBindByUidAndBindFrom(uid, appId, Meta.BindStatus.BIND.getCode());
        if (count > 0) {
            throw new CjjClientException(ErrorCodes.ERR_WECHAT_BIND, ErrorMsgs.ERR_WECHAT_BIND);
        }

        WeixinUser weixinUser = new WeixinUser();
        weixinUser.setUid(uid);
        weixinUser.setOpenId(openId);
        weixinUser.setUnionId(unionId);
        weixinUser.setBindFrom(appId);
        weixinUser.setBindAt(new Date());
        weixinUser.setBindStatus(Meta.BindStatus.BIND.getCode());

        // 兼容没有unionId的情况，数据库要求该字段不为空
        if (StringUtils.isBlank(weixinUser.getUnionId())) {
            weixinUser.setUnionId(UUID.randomUUID().toString());
        }
        // 用户是否绑定了这个公众号的任意一个微信用户。
        boolean alreadyBind = checkWeixinBind(weixinUser);

        // 保存或更新
        // 如果openid存在，则更新。
        // 如果appid+unionid存在，则更新。
        thirdPartyUserGzhProxy.save(weixinUser); // 调用量很少，日调用量68，来源 loanweb

        // 抛出微信绑定账号事件
        if (!alreadyBind) {
            eventsProducer.sendWeixinBindAccount(uid, appId, openId, weixinUser.getUnionId());
        }

        return SessionResp.builder().uid(uid).sessionId(userService.generateSessionId(uid)).longSessionId(userService.generateLongSessionId(uid, traceBo)).build();// 调用量很少，三天1400个
    }

    private boolean checkWeixinBind(WeixinUser weixinUser) {
        int size = thirdPartyUserGzhProxy.countBindByUidAndBindFrom(weixinUser.getUid(), weixinUser.getBindFrom(), Meta.BindStatus.BIND.getCode());
        if (size > 0) {
            return true;
        } else {
            return false;
        }
    }

    public boolean checkHbWeixinBind(String uid) {
        int size = thirdPartyUserGzhProxy.countHbBindByUidAndBindFrom(uid, getHbWeixinAccountList(), Meta.BindStatus.BIND.getCode());
        if (size > 0) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 获取还呗微信公众号，
     * 后续使用缓存
     *
     * @return
     */
    private List<String> getHbWeixinAccountList() {
        List<String> hbWeixinAccounts = new ArrayList<>();
        InternalAppResp resp = wxgatewayFeignClient.getInternalApp(configs.getHbPublicAccountWeixinId());
        String hbAccountWeixinAccount = resp.getAppId();
        hbWeixinAccounts.add(hbAccountWeixinAccount);

        resp = wxgatewayFeignClient.getInternalApp(configs.getHbAppWeixinId());
        String hbAppWeixinAccount = resp.getAppId();
        hbWeixinAccounts.add(hbAppWeixinAccount);
        return hbWeixinAccounts;
    }

    // 调用此方法前应提前查询用户有效性及状态，典型的查询接口是 `GET /web-wechat/api/mobile-next`
    // 调用量少，日调用量26
    public SessionResp loginAndBind(WeixinLoginAndBindForm form) {
        User user = userDao.findOneByMobileWithAllStatus(form.getMobile());
        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "MOBILE: " + form
                    .getMobile());
        } else if (user.getStatus() != null && user.getStatus() == Meta.Status.CLOSED) {
            if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL, "mobile:" + form.getMobile());
            } else {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED, "mobile:" + form.getMobile());
            }
        }

        TraceBo traceBo = new TraceBo();
        traceBo.setBizTraceId(UUID.randomUUID().toString());
        traceBo.setBizTraceId(UUID.randomUUID().toString());
        traceBo.setLoginType("wechat");

        String uid = user.getUid();
        userService.verifyCipherLoginPwd(uid, form.getCipherLoginPwd(), form.getSkVersion());

        return this.bind(uid, form.getAppId(), form.getOpenId(), form.getUnionId(),traceBo);// 调用量少，日调用量26
    }

    // 调用此方法前应提前查询用户有效性及状态，典型的查询接口是 `GET /web-wechat/api/mobile-next`
    // 调用量很少，日调用量42
    public SessionResp registerAndBind(WeixinRegisterAndBindForm form) {
        User user = userDao.findOneByMobile(form.getMobile());
        if (user != null) {
            throw new CjjClientException(ErrorCodes.ERR_MOBILE_IN_USE, ErrorMsgs.ERR_MOBILE_IN_USE, "MOBILE: " + form
                    .getMobile());
        }

        // FIXME: 微信端暂时没有这些值
        // String referer = "";
        // DeviceInfo deviceInfo = null;
        // String tdId = "";

        TraceBo traceBo = new TraceBo();
        traceBo.setBizTraceId(UUID.randomUUID().toString());
        traceBo.setBizTraceId(UUID.randomUUID().toString());
        traceBo.setLoginType("wechat");

        String uid = userService.setCipherLoginPwd(form.getMobile(), form.getCipherLoginPwd(), form.getSkVersion(), form
                .getVcode(), form.getSeqNo(), traceBo);

        return this.bind(uid, form.getAppId(), form.getOpenId(), form.getUnionId(), traceBo);// 调用量很少，日调用量42
    }

    /**
     * Saves or updates weixin user.
     *
     * @param weixinUser
     */
    public void saveOrUpdate(WeixinUser weixinUser) {
        // 兼容没有unionId的情况，数据库要求该字段不为空
        if (StringUtils.isBlank(weixinUser.getUnionId())) {
            weixinUser.setUnionId(UUID.randomUUID().toString());
        }
        // 保存或更新
        // 如果openid存在，则更新。
        // 如果appid+unionid存在，则更新。
        thirdPartyUserGzhProxy.save(weixinUser); // 日调用量66 来源wxgateway，打开公众号消息记录，不带uid
    }

    /**
     * Gets session by unionId
     *
     * @param unionId
     * @return
     */
    public Map<String, Object> getSession(String unionId) {

        String uid = thirdPartyUserGzhProxy.getUidByUnionId(unionId, Meta.BindStatus.BIND.getCode());

        if (uid == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "unionId=" + unionId);
        }

        if (Objects.equals(configs.getWeiXinGetSessionCheckUserClose(), 1)) {
            User user = userDao.findOneByUid(uid);
            // 测试点
            if (user == null
                    || Meta.Status.CLOSED.equals(user.getStatus())
                    || Meta.Status.CHANGE_MOBILE.equals(user.getStatus())
                    || Meta.Status.API_REPLACE.equals(user.getStatus())
                    || Meta.Status.MOBILE_INVALID.equals(user.getStatus())
            ) {
                throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "unionId=" + unionId);
            }
        }

        TraceBo traceBo = new TraceBo();
        traceBo.setBizTraceId(UUID.randomUUID().toString());
        traceBo.setBizTraceId(UUID.randomUUID().toString());
        traceBo.setLoginType("wechatUnionId");

        Map<String, Object> result = Maps.newHashMap();
        result.put("uid", uid);
        result.put("sessionId", userService.generateSessionId(uid));
        result.put("longSessionId", userService.generateLongSessionId(uid, traceBo)); // 根据UnionId获取session
        return result;
    }

    /**
     * Gets openId by uid and appId
     *
     * @param uid
     * @param appId
     * @return
     */
    public Map<String, Object> getOpenId(String uid, String appId) {

        String openId = null;

        if(Objects.equals(configs.getNewGetOpenId(),1)){
            openId = getOpenIdV2(uid,appId);
        }else{
            //先判断是否绑定，查询openId，因为只查询到绑定过还呗用户的openId
            if (!isBindHb(uid)){
                throw new CjjClientException(ErrorCodes.ERR_USER_NOT_BIND, ErrorMsgs.ERR_USER_NOT_BIND, "uid=" + uid + ", appId=" + appId);
            }
            openId = thirdPartyUserGzhProxy.getOpenIdByUidAndBindFrom(uid, appId);
        }

        if (openId == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "uid=" + uid + ", appId=" + appId);
        }

        Map<String, Object> result = Maps.newHashMap();
        result.put("openId", openId);
        return result;
    }

    private String getOpenIdV2(String uid, String appId){
        ThirdIdsGetResp thirdIds = thirdIdsRecordProxyService.
                getUserThirdInfoByUidAndAppIdAndThirdPartyPlatform(appId,ThirdPartyPlatformEnum.WEIXIN.getCode(), uid);

        String openId = null;

        //判断是否存公众号信息
        if(Objects.nonNull(thirdIds)){
            openId = thirdIds.getOpenId();
        }else{
            ThirdIdsGetResp thirdIdsAll = thirdIdsRecordProxyService.
                    getLastedThirdPartyPlatformUserByUid(ThirdPartyPlatformEnum.WEIXIN.getCode(), uid);

            //不存在其他登录信息
            if(Objects.isNull(thirdIdsAll)){
                openId = thirdPartyUserGzhProxy.getOpenIdByUidAndBindFrom(uid, appId);
            }else{
                openId = thirdPartyUserGzhProxy.getOpenIdByUnionIdAndBindFrom(thirdIdsAll.getUnionId(), appId);
            }
        }

        return openId;
    }

    /**
     * Get openId by unionId And appId
     * openId null is accepted
     *
     * @param unionId
     * @param appId
     * @return
     */
    public Map<String, Object> getOpenIdByUnionIdAndAppId(String unionId, String appId) {
        //先判断是否绑定，查询openId，因为只查询到绑定过还呗用户的openId
        String uid = thirdPartyUserGzhProxy.getUidByUnionId(unionId, Meta.BindStatus.BIND.getCode());
        if (StringUtils.isEmpty(uid)){
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_BIND, ErrorMsgs.ERR_USER_NOT_BIND, "uid=" + uid + ", appId=" + appId);
        }
        String openId = thirdPartyUserGzhProxy.getOpenIdByUnionIdAndBindFrom(unionId, appId);

        Map<String, Object> result = Maps.newHashMap();
        result.put("openId", StringUtils.isBlank(openId) ? null : openId);
        return result;
    }

    /**
     * Gets user info by openId.
     *
     * @param openId
     * @return
     */
    public Map<String, Object> getUserInfoByOpenId(String openId) {

        WeixinUser weixinUser = thirdPartyUserGzhProxy.getByOpenId(openId);

        Map<String, Object> result = Maps.newHashMap();
        if (weixinUser != null) {
            result.put("nickname", weixinUser.getNickname());
            if (StringUtils.isNotBlank(weixinUser.getUid())) {
                result.put("uid", weixinUser.getUid());
                User user = userDao.getUserBasic(weixinUser.getUid());
                if (user != null) {
                    result.put("mobile", MobileUtil.mobileRemoveSuffix(user.getMobile()));
                }
            }
        }

        return result;
    }

    public void follow(String appId, String openId, String unionId, String nickname, String userInfo) {
        WeixinUser weixinUser = WeixinUser.builder().userInfo(userInfo).bindFrom(appId).nickname(nickname)
                .openId(openId).unionId(unionId).bindStatus(Meta.BindStatus.UNBIND.getCode()).build();

        if (!StringUtils.isBlank(unionId)) {
            // 根据unionId，查询其他公众号绑定的uid。
            // 相当于给这个公众号自动绑定上uid。
            String uid = thirdPartyUserGzhProxy.getUidByUnionId(unionId, Meta.BindStatus.BIND.getCode());
            if (!StringUtils.isBlank(uid)) {
                weixinUser.setUid(uid);
            }
        }
        // 兼容没有unionId的情况，数据库要求该字段不为空
        if (StringUtils.isBlank(weixinUser.getUnionId())) {
            weixinUser.setUnionId(UUID.randomUUID().toString());
        }
        thirdPartyUserGzhProxy.follow(weixinUser);
        //发送微信关注消息给神策
        sendWechatFollowMsg(openId, appId, WEIXIN_FOLLOW);
    }

    public void unfollow(String appId, String openId) {
        thirdPartyUserGzhProxy.unfollow(openId, appId);
        //发送微信取关消息给神策
        sendWechatFollowMsg(openId, appId, WEIXIN_UNFOLLOW);
    }


    public List<String> getBindFromByUid(String uid) {
        return thirdPartyUserGzhProxy.getBindFromByUid(uid, Meta.BindStatus.BIND.getCode());
    }

    public List<Map<String, String>> getBindFollowFromByUid(String uid) {
        return thirdPartyUserGzhProxy.getBindFollowFromByUid(uid);
    }

    // 无调用
//    public int updateUid(String uid, String unionId) {
//        return thirdPartyUserGzhProxy.updateUid(uid, unionId);
//    }

    public void updateUidAndBindAt(String uid, String unionId, Date bindAt, String bindFrom) {
        //
        thirdPartyUserGzhProxy.updateUidAndBindatByUnionidAndBindfrom(uid, unionId, bindAt, bindFrom);
        thirdPartyUserGzhProxy.updateUidByUnionidAndBindfrom(uid, unionId, bindFrom);
    }

    public boolean isFollowHb(String uid, String bindFrom) {
        int size = thirdPartyUserGzhProxy.countFollowedHbWeixin(uid, bindFrom);
        if (size > 0) {
            return true;
        } else {
            return false;
        }
    }

    //发送微信关注消息给神策
    private void sendWechatFollowMsg(String openId, String appId, String type) {
        WeixinUser weixinUser = thirdPartyUserGzhProxy.getWinxinUserByOpenId(openId);
        Map<String, Object> params = new HashMap<>();
        params.put("openId", openId);
        params.put("appId", appId);
        if (weixinUser != null) {
            if (StringUtils.isNotBlank(weixinUser.getUid())) {
                params.put("uid", weixinUser.getUid());
            }
            if (StringUtils.isNotBlank(weixinUser.getUnionId())) {
                params.put("unionId", weixinUser.getUnionId());
            }
        }

        Date date = new Date();
        params.put("type", type);
        params.put("operateAt", date);
        params.put("operateAtStr", DateUtil.convert2Str(date, DateUtil.NYRSFM_1));
        eventsProducer.sendWeixinFollow(params);
    }

    //根据unionId查询uid
    public String getUidByUnionId(String unionId) {
        String uid = thirdPartyUserGzhProxy.getUidByUnionId(unionId, Meta.BindStatus.BIND.getCode());
        if (uid == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "unionId=" + unionId);
        }
        return uid;
    }

    public Boolean getFollowInfoByOpenidAndAppId(String openId,String appId){
        String status = thirdPartyUserGzhProxy.getFollowInfoByOpenidAndAppId(openId,appId);
        return StringUtils.equals(status, "FOLLOWING");
    }


    /**
    * @author Fcb
    * @date 2019-09-06
    * @params [uid]
    * @return cn.caijiajia.user.common.resp.UnbindWxResp
    * @description 微信解绑
    */
    public UnbindWxResp unbindWx(String uid) {
        UnbindWxResp unbindWxResp = new UnbindWxResp();
        unbindWxResp.setUnBind(thirdPartyUserGzhProxy.updateWxBindStatus(uid, Meta.BindStatus.UNBIND.getCode()) > 0);

//        thirdIdsRecordService.updateUnBind(uid,ThirdPartyPlatformAppTypeEnum.GZH.getCode(), ThirdPartyPlatformStatusEnum.GZH_UN_BIND.getCode());

        return unbindWxResp;
    }

    /**
     * 根据uid获取所有openid
     * @param uid
     * @return
     */
    public List<String> getOpenidByUid(String uid) {
        return thirdPartyUserGzhProxy.getOpenidByUid(uid);
    }

    /**
    * @author Fcb
    * @date 2020/1/10
    * @params [uid]
    * @return boolean
    * @description 判断某个uid是否绑定过还呗，判断逻辑是uid在表中有绑定的记录，则认为绑定
    */
    public boolean isBindHb(String uid){
        return thirdPartyUserGzhProxy.countWxBindStatus(uid, Meta.BindStatus.BIND.getCode()) > 0;
    }

    /**
     * 删除微信绑定信息
     * @param uid uid
     * @return return
     */
    public int delWechatData(String uid){
		return thirdPartyUserGzhProxy.delWechatData(uid);
    }
}
