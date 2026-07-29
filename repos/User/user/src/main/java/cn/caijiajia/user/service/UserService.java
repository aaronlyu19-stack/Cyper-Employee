/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.service;


import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizevent.enums.TrackingHierarchy;
import cn.caijiajia.bizevent.enums.TrackingStatus;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.bizevent.service.TrackingProducer;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.channelcoreconfig.common.api.ChannelCoreApiConfigRetriever;
import cn.caijiajia.channelcoreconfig.common.api.enums.ConfigKeyEnum;
import cn.caijiajia.channelcoreconfig.common.api.req.ChannelApiConfigObtainReq;
import cn.caijiajia.config.starter.core.rule.RuleContext;
import cn.caijiajia.config.starter.core.threadlocal.RuleDataThreadLocal;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.ContactSourceSceneEnum;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.customer.CustomerUpdateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.sdk.CustomerContactFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerOpenApiFeignClientProxy;
import cn.caijiajia.deviceinfo.common.bo.DeviceBo;
import cn.caijiajia.deviceinfo.common.bo.UserAuthorizedDeviceBo;
import cn.caijiajia.deviceinfo.common.req.AuthorizedDeviceDelReq;
import cn.caijiajia.deviceinfo.common.resp.DeviceResp;
import cn.caijiajia.deviceinfo.rpc.DeviceInfoFeignClient;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.feignclient.ContractMappingRuleFeignClient;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.kms.starter.CredentialsClient;
import cn.caijiajia.kms.starter.SecretKeyClient;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.passplus.common.constants.ErrorResponseConstants;
import cn.caijiajia.passplus.common.req.PasswordReq;
import cn.caijiajia.passplus.common.resp.PasswordSetResp;
import cn.caijiajia.passplus.common.resp.PasswordVerificationResp;
import cn.caijiajia.passplus.feignclient.PassplusServiceFeignClient;
import cn.caijiajia.personas.common.req.*;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.riskbizcore.common.req.SafeCheckReq;
import cn.caijiajia.riskbizcore.common.resp.SafeCheckResp;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import cn.caijiajia.securityservice.common.req.*;
import cn.caijiajia.securityservice.common.resp.DecryptedResp;
import cn.caijiajia.securityservice.common.resp.SecretKeyInfo;
import cn.caijiajia.user.bo.UserCountBo;
import cn.caijiajia.user.bo.VerifySessionMessageConfig;
import cn.caijiajia.user.bo.WhiteListAccountConfig;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.constant.Meta.MobileNext;
import cn.caijiajia.user.common.constant.Meta.OtpType;
import cn.caijiajia.user.common.constant.Meta.SmsType;
import cn.caijiajia.user.common.constant.Meta.VcodeType;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.common.msg.LoginMsg;
import cn.caijiajia.user.common.req.UserRegistryReq;
import cn.caijiajia.user.common.req.*;
import cn.caijiajia.user.common.resp.*;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.consumer.CustomerInfo;
import cn.caijiajia.user.consumer.MsgQueueConsumer;
import cn.caijiajia.user.controller.UserRegistryController;
import cn.caijiajia.user.dao.DynamicDataSource;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.dao.UserRegistryDao;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.event.RegisterEvent;
import cn.caijiajia.user.feignDelegate.*;
import cn.caijiajia.user.form.CipherTextForm;
import cn.caijiajia.user.form.UserProfileForm;
import cn.caijiajia.user.mapper.*;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.user.producer.msg.EsignMsg;
import cn.caijiajia.user.utils.*;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import cn.caijiajia.utils.Utils;
import cn.caijiajia.utils.crypto.Base64Utils;
import cn.caijiajia.utils.crypto.TripleDesUtils;
import cn.caijiajia.vcode.common.req.SendVCodeReq;
import cn.caijiajia.vcode.common.req.VerifyVCodeReq;
import cn.caijiajia.vcode.feignclient.VcodeFeignClient;
import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.dozer.Mapper;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * @author Elliott
 */
@Service
@Slf4j
public class UserService {
    public static final String CODE = "code";
    public static final String MESSAGE = "message";
    private static final Integer USER_PASSWORD_EMPTY = 2001;
    private static Logger logger = LoggerFactory.getLogger(UserService.class);
    private static final String userSaveLock = "user:user:save:lock:%s";

    @Autowired
    private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfig switchConfig;

    @Autowired
    private SecurityserviceFeignDelegator securityserviceFeignDelegator;

    @Autowired
    private VcodeFeignClient vcodeFeignClient;

    @Autowired
    private Mapper dozerMapper;

    @Autowired
    private SessionMapper sessionMapper;

    @Autowired
    private LongSessionMapper longSessionMapper;

    @Autowired
    private UserPendingMessageMapper userPendingMessageMapper;

    @Autowired
    private UserChannelMapper userChannelMapper;

    @Autowired
    private AppActionMapper appActionMapper;

    @Autowired
    private UserFirstLoginRecordMapper userFirstLoginRecordMapper;

    @Resource(name = "taskExecutor")
    private Executor taskExecutor;

    @Value("${user.systemusertoken}")
    private String systemUserToken;

    @Autowired
    private SensitiveWordsLookupService sensitiveWordsLookupService;

    @Autowired
    private UserLoanDelegator userLoanDelegator;

    @Autowired
    private SecurityserviceDelegator securityserviceDelegator;

    @Autowired
    private UserEventsProducer userEventsProducer;

    @Autowired
    private UserAuthorizedDeviceMapper userAuthorizedDeviceMapper;

    @Autowired
    private UserLoginRecordMapper userLoginRecordMapper;

    @Autowired
    private CardUserFeignClient cardUserFeignClient;

    @Autowired
    private UserLockRegisterMapper userLockRegisterMapper;

    @Autowired
    private UserMobileHashMapper userMobileHashMapper;

    @Resource(name = "userRedisClient")
    private RedisClient redisClient;

    @Autowired
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Autowired
    private PassplusServiceFeignClient passplusServiceFeignClient;

    @Autowired
    private PersonasFeignClient personasFeignClient;

    @Autowired
    private DeviceInfoFeignClient deviceInfoFeignClient;

    @Autowired
    private ClosedUserService closedUserService;

    @Autowired
    private AppService appService;

    @Autowired
    private WeixinUserLoginService weixinUserLoginService;

    @Autowired
    private CredentialsClient credentialsClient;

    @Autowired
    private ETunnelDelegator eTunnelDelegator;

    @Autowired
    private LoginPasswordService loginPasswordService;
    @Autowired
    private UserExtendInfoService userExtendInfoService;

    @Resource
    private DistributedLock distributedLock;

    @Autowired
    private EsignFeignDelegator esignFeignDelegator;

    @Autowired
    private ContractMappingRuleFeignClient contractMappingRuleFeignClient;

    @Autowired
    private FirstLoginService firstLoginService;

    @Autowired
    private UserTemp1Mapper userTemp1Mapper;

    @Autowired
    private SecretKeyClient secretKeyClient;

    @Autowired
    private LogoutEventService logoutEventService;

    @Autowired
    private UserOtherDeviceLoginService userOtherDeviceLoginService;
    @Autowired
    private CustomerContactFeignClientProxy customerContactFeignClientProxy;

    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private UserRegistryController userRegistryController;

    @Autowired
    private TrackingProducer trackingProducer;

    @Autowired
    private UserRegistryDao userRegistryDao;

    @Autowired
    private SessionExpireReasonService sessionExpireReasonService;

    @Autowired
    private CustomerOpenApiFeignClientProxy customerOpenApiFeignClientProxy;

    @Autowired
    private CustomerDelegator customerDelegator;
    @Autowired
    private UserDao userDao;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserStatusSwitchService userStatusSwitchService;

    @Autowired
    private MsgQueueConsumer msgQueueConsumer;


    @Autowired
    private WeixinUserLoginThirdPartyService weixinUserLoginThirdPartyService;

    @Autowired
    private ThirdUserLoginService thirdUserLoginService;

    @Autowired
    private ChannelCoreApiConfigRetriever channelCoreApiConfigRetriever;


    @Autowired
    private IpAggregationService ipAggregationService;


    /**
     * 请求注册／密码更改等的验证动码
     *
     * @param mobile
     * @param type
     * @return
     */
    public VcodeResp requestVcode(String mobile, String type, String smsType) {
        if (!PhoneNumUtils.validateMobile(mobile, configs.getMobileRegex())) {
            throw new CjjClientException(ErrorCodes.ERR_NOT_A_MOBILE_NUM, ErrorMsgs.ERR_NOT_A_MOBILE_NUM,
                    ErrorMsgs.ERR_NOT_A_MOBILE_NUM);
        }

        VcodeType vcodeType = VcodeType.getVcodetype(type);

        if (vcodeType == null) {
            throw new CjjClientException(ErrorCodes.ERR_VCODE_TYPE_NOT_SUPPORTED, ErrorMsgs.ERR_COMMON_ERROR_FOR_SHOW,
                    ErrorMsgs.ERR_VCODE_TYPE_NOT_SUPPORTED);
        }

        if (vcodeType == VcodeType.REGISTER || vcodeType == VcodeType.BINDMOBILE || vcodeType == VcodeType.CHANGELOGINPWD) {
            User user = userDao.findOneByMobileWithAllStatus(mobile);
            if (user != null) {
                if (Meta.Status.CLOSED.equals(user.getStatus())) {
                    if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_OFF == configs.getUserCancelReRegisterSwitch()) {
                        throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
                    }
                }

                if (vcodeType == VcodeType.REGISTER || vcodeType == VcodeType.BINDMOBILE) {
                    if (!Meta.Status.NO_PASSWORD.equals(user.getStatus()) && UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_OFF == configs.getUserCancelReRegisterSwitch()) {
                        // 由于 user_cancel_re_register_switch 的值是1，所以不会走这里
                        throw new CjjClientException(ErrorCodes.ERR_MOBILE_IN_USE,
                                getErrorMobileInUse(user.getFromAppName()), "mobile: " + mobile);
                    }
                }
            }
        }
        if (isUserLockRegister(mobile)) {
            throw new CjjClientException(ErrorCodes.ERR_CHANGE_MOBILE_AUDITING_CODE, ErrorMsgs.ERR_CHANGE_MOBILE_AUDITING_MSG);
        }

        Map<String, Object> map = vcodeFeignClient
                .sendVCode(SendVCodeReq.builder().mobile(mobile).type(vcodeType.getCode()).smsType(smsType).build());
        JSONObject json = new JSONObject(map);
        VcodeResp resp = new VcodeResp();
        resp.setSeqNo(json.getString("seqNo"));
        resp.setVcodeLen(json.getInteger("vcodeLen"));
        return resp;
    }

    /**
     * 请求注册／密码更改等的验证动码
     *
     * @param cipherTextForm
     * @param type
     * @return
     */
    public VcodeResp requestVcode(CipherTextForm cipherTextForm, String type) {

        DecryptReq req = new DecryptReq();
        req.setC(cipherTextForm.getC());
        req.setToken(cipherTextForm.getToken());

        DecryptedResp decrypted = securityserviceFeignDelegator.decrypt(req);

        JSONObject reqInJson = JSON.parseObject(decrypted.getPlainRequest());

        String mobile = reqInJson.getString("mobile");
        String smsType = reqInJson.getString("smsType");

        return requestVcode(mobile, type, smsType);

    }

    /**
     * 设置登录密码
     *
     * @param c
     * @param token
     * @param deviceInfo
     * @return
     */
    @Transactional
    // 无调用量
    public Map<String, Object> setLoginPwd(String c, String token, String cjjId, String tdId, DeviceInfo deviceInfo, String inviteCode) {

        DecryptReq req = new DecryptReq();
        req.setC(c);
        req.setToken(token);
        DecryptedResp decrypted = securityserviceFeignDelegator.decrypt(req);

        JSONObject reqInJson = JSON.parseObject(decrypted.getPlainRequest());

        String mobile = reqInJson.getString("mobile");
        String cipherLoginPwd = reqInJson.getString("cipherLoginPwd");
        String vcode = reqInJson.getString("vcode");
        if (vcode == null) {
            vcode = reqInJson.getString("vCode");
        }
        String seqNo = reqInJson.getString("seqNo");

        // Pass when there is no exception
        vcodeFeignClient.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(vcode).build());

        if ("userloan".equals(ParameterThreadLocal.getRequester())) {
            // 老还呗forward过来的deviceInfo信息在 c 里
            deviceInfo = JSON.parseObject(decrypted.getPlainRequest(), DeviceInfo.class);
        }

        String uid = setLoginPwdWithLock(mobile, cipherLoginPwd, decrypted.getSkVersion(), reqInJson.getString("referer"), deviceInfo, cjjId, tdId, inviteCode, null);// 无调用量

        Map<String, Object> result = Maps.newHashMap();
        result.put("uid", uid);

        if ("userloan".equals(ParameterThreadLocal.getRequester())) {
            // 老还呗在这个接口中直接 session
            result.put("sessionId", generateSessionId(uid));
            result.put("longSessionId", generateLongSessionId(uid, null)); // 无调用量
        }

        return result;
    }

    @Transactional
    //调用量很少，三天800个
    public String setCipherLoginPwd(String mobile, String cipherLoginPwd, Integer skVersion, String vcode, String seqNo, TraceBo traceBo) {
        vcodeFeignClient.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(vcode).build());
        return setLoginPwdWithLock(mobile, cipherLoginPwd, skVersion, "", null, ParameterThreadLocal.getCjjId(), "", "", traceBo);//调用量很少，三天800个
    }

    // 调用量很少，三天800个
    private String setLoginPwdWithLock(String mobile, String cipherLoginPwd, int skVersion, String referer,
                                       DeviceInfo deviceInfo, String cjjId, String tdId, String inviteCode, TraceBo traceBo) {
        boolean lock = false;
        try {
            lock = distributedLock.tryLock(String.format(userSaveLock, mobile));
            if (!lock) {
                throw new CjjServerException(422,
                        "访问太频繁了，请稍后再试！");
            }
            return setLoginPwd(mobile, cipherLoginPwd, skVersion, referer, deviceInfo, cjjId, tdId, inviteCode, traceBo);
        } finally {
            if (lock) {
                distributedLock.unlock(String.format(userSaveLock, mobile));
            }
        }
    }


    // 调用量很少，三天800个
    private String setLoginPwd(String mobile, String cipherLoginPwd, int skVersion, String referer,
                               DeviceInfo deviceInfo, String cjjId, String tdId, String inviteCode, TraceBo traceBo) {
        User user = userDao.findOneByMobileWithAllStatus(mobile);
        String uid = user == null ? null : user.getUid();
        if (user == null) {
            uid = generateUid(mobile, traceBo);
        } else if (configs.getUserCancelReRegisterSwitch() == UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON
                && Meta.Status.CLOSED.equals(user.getStatus())) {
            // 这个开关会走这里
            updateClosedUserMobile(mobile, traceBo);
            user = null;
            uid = generateUid(mobile, traceBo);
        } else {
            log.warn("不应该走到这里！");
        }

        LoginPasswordReq req = new LoginPasswordReq();
        req.setCipherLoginPwd(cipherLoginPwd);
        req.setSkVersion(skVersion);
        req.setUid(uid);
        // 测试点
        if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
            log.info("用户设置还是重置密码，走新逻辑");
            if (loginPasswordService.userIsSetLoginPassword(uid)) {
                // 已经设置过密码，则重置密码
                loginPasswordService.resetLoginPassword(req);
            } else {
                loginPasswordService.setLoginPassword(req);
            }
        } else {
            if (Objects.nonNull(user) && Objects.isNull(user.getStatus())) {
                // 已经设置过密码，则重置密码
                loginPasswordService.resetLoginPassword(req);
            } else {
                loginPasswordService.setLoginPassword(req);
            }
        }

        if (user == null) {
            user = new User(uid, mobile);
            user.setReferer(referer);
            user.setNickname(configs.getDefaultNicknamePrefix() + sum(uid));
            String fromAppName = ParameterThreadLocal.getRequestChannel();
            user.setFromAppName(fromAppName);
            if (!"hbzc".equals(fromAppName) && !"mobzc".equals(fromAppName) && !"advisorzc".equals(fromAppName)
                    && !"hbjs".equals(fromAppName)) {
                user.setFirstCjjId(ParameterThreadLocal.getCjjId());
            }
            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                user.setStatus(Meta.Status.NORMAL);
            }
            userDao.save(user);
            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                userRegistryDao.updateStatusByUid(Meta.Status.NORMAL.name(), uid);
            }
            // 发布注册事件
            publishRegisterEvent(mobile, uid, traceBo == null ? null : traceBo.getBizBehaviorId(),null);
            // 服务端埋点（用户登录注册创建账号）
            sendCreateUserTrackingMessage(user.getMobile(), user.getUid(), user.getCreatedAt(), traceBo == null ? null : traceBo.getBizBehaviorId());
            // 数据库迁移阿里云，原user上的触发器删除（insert into user_mobile_hash(mobile_md5, uid, mobile) values (md5(new.mobile), new.uid, new.mobile) on duplicate key update uid = new.uid），改用java实现
            if (Objects.equals(configs.getMobileHashAddIdRollback(), 0)) {
                userMobileHashMapper.saveOrUpdate(user.getMobile(), user.getUid());
            }
            // 正常注册时需要记录来源渠道(若有)
            if (StringUtils.isNotBlank(ParameterThreadLocal.getTrackingCampaign())) {
                UserChannel userChannel = new UserChannel(uid, mobile, ParameterThreadLocal.getRequestChannel(),
                        ParameterThreadLocal.getTrackingCampaign());
                userChannelMapper.save(userChannel);
            }


            // 统一用户后，该接口仅在还呗中登记设备创建日志
            createUserInHb(uid, mobile, deviceInfo);

            // 推送事件入消息队列
            userEventsProducer.sendSignUp(uid, mobile, referer, cjjId, tdId,
                    deviceInfo == null ? null : (StringUtils.isNotBlank(deviceInfo.getIdfaUuid()) ? deviceInfo
                            .getIdfaUuid() : deviceInfo.getImei()), inviteCode);

        } else if (user.getStatus() != null) {
            if (Meta.Status.NO_PASSWORD.equals(user.getStatus())) {
                // 测试点
                if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                    // 开关打开时，不再更新成null，因为已经写入了新状态normal
                } else {
                    // 设置完登录密码后更新用户状态
                    userDao.updateUserStatusNull(uid);
                }
            } else if (Meta.Status.CLOSED.equals(user.getStatus())) {
                if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                    throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL);
                } else {
                    throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
                }
            }
        }

        return uid;
    }

    private void sendCreateUserFailTrackingMessage(String mobile, String bizBehaviorId, String errorCode, String errorMsg) {
        try {
            if (Objects.equals(switchConfig.getRegisterErrorServerTracking(), 0)) {
                return;
            }
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .bizActionCode("user_login_register_createAccount")
                    .eventCode(TrackingEventCode.USER_SERVER_REGISTER_CREATEACCOUNT)
                    .eventVersion(1)
                    .bizBehaviorId(bizBehaviorId)
                    .cjjId(ParameterThreadLocal.getCjjId())
                    .ext1(mobile)
                    .ext3(ParameterThreadLocal.getRequestChannel())
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventTime(new Date().getTime())
                    .status(TrackingStatus.FAIL)
                    .errCode(errorCode)
                    .errMsg(errorMsg)
                    .build();
            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.info("上报服务端埋点异常", e);
        }
    }


    private void sendCreateUserTrackingMessage(String mobile, String uid, Date createdAt, String bizBehaviorId) {
        try {
            if (Objects.equals(switchConfig.getServerTracking(), 0)) {
                return;
            }
            String isApi = null;
            if (Objects.equals(switchConfig.getCreateAccountIsApi(), 1) && StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannel())) {
                ChannelApiConfigObtainReq req = new ChannelApiConfigObtainReq();
                req.setChannelCode(ParameterThreadLocal.getRequestChannel());
                req.setConfigKey(ConfigKeyEnum.CHANNEL_PARTNER_CONFIG);
                Object result = channelCoreApiConfigRetriever.retrieveConfig(req);
                if (result != null) {
                    isApi = "true";
                }else{
                    isApi = "false";
                }
            }

            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .bizActionCode("user_login_register_createAccount")
                    .eventCode(TrackingEventCode.USER_SERVER_REGISTER_CREATEACCOUNT)
                    .eventVersion(1)
                    .bizBehaviorId(bizBehaviorId)
                    .uid(uid)
                    .cjjId(ParameterThreadLocal.getCjjId())
                    .ext1(mobile)
                    .ext2(uid)
                    .ext3(ParameterThreadLocal.getRequestChannel())
                    .ext4(isApi)
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventTime(createdAt == null ? new Date().getTime() : createdAt.getTime())
                    .status(TrackingStatus.SUCCESS)
                    .build();
            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.info("上报服务端埋点异常", e);
        }
    }


    /**
     * 生成uid逻辑
     */
    private String generateUid(String mobile, TraceBo traceBo) {
        // 急现贷会解除user依赖，保持原样
        if (DataSourceUtil.isJxd()) {
            String uid = UUID.randomUUID().toString();
            return DataSourceUtil.JXD_PREFIX + uid.replaceAll("-", "");
        }

        if (configs.getCustomerGenerateUidSwitch() == 0) {
            return UUID.randomUUID().toString();
        }

        // uid去客户中心生成
        CustomerInfoRes register;
        if (configs.getUserCancelReRegisterSwitch() == 0) {
            register = personasFeignClient.register(mobile);
        } else {
            if (configs.getGenerateUidWay() == 0) {
                register = personasFeignClient.registerV2(mobile, true);
            } else if (configs.getGenerateUidWay() == 1) {
                register = personasFeignClient.registerV2(mobile, false);
            } else if (configs.getGenerateUidWay() == 2) {
                log.info("注册走user本地");
                UserRegistryReq userRegistryReq = new UserRegistryReq();
                userRegistryReq.setMobile(mobile);
                userRegistryReq.setTraceBo(traceBo);
                UserRegistryResp resp = userRegistryController.userRegistry(userRegistryReq);
                if (resp == null) {
                    register = null;
                } else {
                    register = new CustomerInfoRes();
                    register.setUid(resp.getUid());
                }
            } else {
                List<User> closedUsers = userDao.findClosedUserByMobile(mobile);
                register = personasFeignClient.registerV2(mobile, CollectionUtils.isNotEmpty(closedUsers));
            }
        }

        if (register == null) {
            log.warn("客户中心生成uid接口调用失败：{}" + mobile);
            throw new CjjClientException(ErrorCodes.ERR_COMMON_ERROR_FOR_SHOW, ErrorMsgs.ERR_COMMON_ERROR_FOR_SHOW);
        }

        String uid = register.getUid();
        if (StringUtils.isBlank(uid)) {
            log.warn("客户中心生成uid为空：{}" + mobile);
            throw new CjjClientException(ErrorCodes.ERR_COMMON_ERROR_FOR_SHOW, ErrorMsgs.ERR_COMMON_ERROR_FOR_SHOW);
        }
        log.info("客户中心生成uid为：{} ， mobile : {}", uid, mobile);
        return uid;
    }

    /**
     * 修改登陆密码
     *
     * @param c
     * @param token
     * @return
     */
    public void modifyLoginPwd(String c, String token) {
        DecryptReq req = new DecryptReq();
        req.setC(c);
        req.setToken(token);
        DecryptedResp decrypted = securityserviceFeignDelegator.decrypt(req);

        JSONObject reqInJson = JSON.parseObject(decrypted.getPlainRequest());
        String uid = reqInJson.getString("uid");
        String cipherOriLoginPwd = reqInJson.getString("cipherOriLoginPwd");
        String cipherNewLoginPwd = reqInJson.getString("cipherNewLoginPwd");
        int skVersion = decrypted.getSkVersion();

        LoginPasswordReq pwdReq = new LoginPasswordReq();
        pwdReq.setCipherLoginPwd(cipherOriLoginPwd);
        pwdReq.setSkVersion(skVersion);
        pwdReq.setUid(uid);

        LoginPasswordReq newPwdReq = new LoginPasswordReq();
        newPwdReq.setCipherLoginPwd(cipherNewLoginPwd);
        newPwdReq.setSkVersion(skVersion);
        newPwdReq.setUid(uid);

        // securityserviceFeignDelegator.verifyLoginPassword(pwdReq);
        // securityserviceFeignDelegator.setLoginPassword(newPwdReq);
        loginPasswordService.modifyLoginPassword(pwdReq, newPwdReq);
    }

    private String getErrorMobileInUse(String fromAppName) {
        String errorMsg = ErrorMsgs.ERR_MOBILE_IN_USE;
        if (StringUtils.isNotBlank(fromAppName)) {
            Map<String, Object> errorMobileInUseConfig = configs.getErrorMobileInUse();
            Set<Map.Entry<String, Object>> entries = errorMobileInUseConfig.entrySet();
            for (Map.Entry<String, Object> entry : entries) {
                String key = entry.getKey();
                if (fromAppName.startsWith(key)) {
                    String tmp = (String) entry.getValue();
                    if (tmp != null) {
                        errorMsg = tmp;
                    }
                    break;
                }
            }
        }
        return errorMsg;
    }

    public UserVo login(String c, String token, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {
        LoginMsg msg = new LoginMsg();
        msg.setCjjid(deviceInfo != null && deviceInfo.getCjjId() != null ?
                deviceInfo.getCjjId() : ParameterThreadLocal.getCjjId());
        msg.setRequestChannel(ParameterThreadLocal.getRequestChannel());
        msg.setDeviceInfo(deviceInfo);
        try {
            UserVo userVo = doLogin(c, token, deviceInfo, traceBo);
            msg.setUid(userVo.getUid());
            msg.setSuccess(true);
            // 登录成功后发送成功转到processLogin()中
//            userEventsProducer.sendLoginMsg(msg);
            return userVo;
        } catch (HttpClientException clientEx) {
            if (msg.getCjjid() != null) {
                // 类似 h5的登录失败不发消息
                msg.setParameters(ParameterThreadLocal.getAllParamsMap());
                userEventsProducer.sendLoginMsg(msg);
            }
            // 捕获密码错误，获得错误次数和uid, 密码错误码为2002
            if (clientEx.getErrorResponse() != null && clientEx.getErrorResponse().getCode() == 2002 && StringUtils.isNotBlank(clientEx.getErrorResponse().getDeveloperMessage())) {
                String wrongBody = clientEx.getErrorResponse().getDeveloperMessage();
                JSONObject wrongBodyJson = JSON.parseObject(wrongBody);
                int wrongCount = wrongBodyJson.getIntValue("errorTimes");
                String uid = wrongBodyJson.getString("uid");
                if (wrongCount == configs.getWrongPswdNotiTimes()) {
                    userEventsProducer.wrongPswdNoti(uid, wrongCount);
                }
            }
            throw clientEx;
        } catch (Throwable e) {
            if (msg.getCjjid() != null) {
                // 类似 h5的登录失败不发消息
                msg.setParameters(ParameterThreadLocal.getAllParamsMap());
                userEventsProducer.sendLoginMsg(msg);
            }
            throw e;
        }
    }

    /**
     * 登录
     *
     * @param c
     * @param token
     * @param deviceInfo
     * @return
     * @throws GeneralSecurityException
     */
    public UserVo doLogin(String c, String token, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {

        User user = verifyLoginPwd(c, token);

        return processLogin(user, deviceInfo, true, traceBo);
    }

    /**
     * 登录的常规处理
     *
     * @param user
     * @param deviceInfo
     * @param verifyTrustDevice
     * @return
     * @throws GeneralSecurityException
     */
    public UserVo processLogin(User user, DeviceInfo deviceInfo, boolean verifyTrustDevice, String loginType, TraceBo traceBo) throws GeneralSecurityException {
        if (verifyTrustDevice && configs.getTrustDeviceSwitch() == 1) {
            if ("hb".equals(ParameterThreadLocal.getRequestChannelBase())) {
                if (!verifyDevice(user.getUid(), deviceInfo)) {
                    generateLongSessionId(user.getUid(), traceBo);
                    String sessionId = generateSessionId(user.getUid());
                    throw new CjjClientException(ErrorCodes.ERR_VERIFY_USER_DEVICE_FAILED, ErrorMsgs.ERR_VERIFY_USER_DEVICE_FAILED, sessionId);
                }
            }
        }

        String uid = user.getUid();
        UserVo userVo = dozerMapper.map(user, UserVo.class);
        userVo.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(userVo.getStatus()));
        userVo.setUserToken(generateUserToken(uid));
        userVo.setSessionId(generateSessionId(uid));
        userVo.setLongSessionId(generateLongSessionId(uid, traceBo));
        userVo.setTrustToken(generateTrustToken(uid));

        Date loginAt = new Date();
        boolean firstLogin = false;
        try {
            UserLoginRecord firstLoginRecord = userLoginRecordMapper.getFirstLoginByUid(uid);
            if (firstLoginRecord == null) {
                firstLogin = true;
            }

            if (Objects.equals(configs.getFirstLoginAtSwitch(), 1)) {
                userVo.setFirstLoginAt(firstLoginRecord == null ? loginAt : firstLoginRecord.getCreatedAt());
                if (firstLoginRecord == null && deviceInfo != null) {
                    deviceInfo.setOaid(appService.getOaidByCjjIdAndAppName(deviceInfo.getCjjId(), ParameterThreadLocal.getRequestChannel()));
                }
            }
        } catch (Exception e) {
            log.error("[用户登录] 查询用户首登时间出现异常", e);
        }

        // 设置微信绑定信息
        List<String> bindFrom = thirdPartyUserGzhProxy.getBindFromByUid(uid, Meta.BindStatus.BIND.getCode());
        if (bindFrom != null && bindFrom.size() > 0) {
            userVo.setBindWeixin(bindFrom.toArray(new String[bindFrom.size()]));
        }

        doLoginMore(userVo, user.getMobile(), deviceInfo, loginType);

        // 登录成功后发送消息
        LoginMsg msg = new LoginMsg();
        msg.setDeviceInfo(deviceInfo == null ? new DeviceInfo() : deviceInfo);
        msg.setLoginAt(loginAt);
        msg.setMobile(user.getMobile());
        msg.setCjjid(deviceInfo != null && deviceInfo.getCjjId() != null ?
                deviceInfo.getCjjId() : ParameterThreadLocal.getCjjId());
        msg.setRequestChannel(ParameterThreadLocal.getRequestChannel());
        msg.setUid(userVo.getUid());
        msg.setSuccess(true);
        msg.setFirstLogin(firstLogin);
        msg.setParameters(ParameterThreadLocal.getAllParamsMap());
        userEventsProducer.sendLoginMsg(msg);

        return userVo;
    }

    // 没使用状态
    public UserVo processLogin(User user, DeviceInfo deviceInfo, boolean verifyTrustDevice, TraceBo traceBo) throws GeneralSecurityException {
        return processLogin(user, deviceInfo, verifyTrustDevice, null, traceBo);
    }

    /**
     * 新设备，验证成功后登录
     *
     * @param mobile
     * @param sessionId
     * @param deviceInfo
     * @return
     * @throws GeneralSecurityException
     */
    public UserVo innerLogin(String mobile, String sessionId, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {

        User user = userDao.findOneByMobileWithAllStatus(mobile);
        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS,
                    "mobile:" + mobile);
        } else if (user.getStatus() != null && user.getStatus() == Meta.Status.CLOSED) {
            if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL);
            } else {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
            }
        }

        String uid = user.getUid();
        verifySession(uid, sessionId);
        saveUserAuthorizedDevices(uid, deviceInfo);

        return processLogin(user, deviceInfo, false, traceBo);
    }

    public boolean verifyDeviceByMobile(String mobile, DeviceInfo deviceInfo) {
        User user = userDao.findOneByMobileWithAllStatus(mobile);

        if (user == null) {
            return false;
        }

        return verifyDevice(user.getUid(), deviceInfo);
    }

    /**
     * 验证是否为授信设备
     * 1. 白名单、老版本、Authorized表中授信设备为空，直接返回true
     * 2. 针对安卓
     * a. Authorized表中的授信设备的cjjid和入参一致，直接返回true
     * b. 当设备表中存在和入参相同的安卓id，直接返回true。？？？进行了设备采集就认为是授信设备？（部分灰度）
     * 4. 针对ios
     * a. Authorized表中的Idfa 或者  cjjid 和入参一致，直接返回true
     * b. 若上述条件成立，但该 idfa 和 cjjId 组合第一次出现，则也保存到授信设备表
     * 5. uid命中手机号白名单，直接返回true
     *
     * @param uid        uid
     * @param deviceInfo 设备信息
     * @return 是否是授信设备
     */
    public boolean verifyDevice(String uid, DeviceInfo deviceInfo) {

        List<String> uidWhiteList = configs.getUidWhiteListForDeviceVerify();
        if (uidWhiteList != null && uidWhiteList.contains(uid)) {
            // 白名单直接返回
            return true;
        }

        String osName = ParameterThreadLocal.getOs();
        Integer innerAppVersion = ParameterThreadLocal.getIv();
        String cjjId = ParameterThreadLocal.getCjjId();
        boolean isPastVersion = ("a".equals(osName) && innerAppVersion < 61) || ("i"
                .equals(osName) && innerAppVersion < 10216);
        if (isPastVersion) {
            // 老版本直接返回
            return true;
        }

        // 根据uid查询授权设备
        List<UserAuthorizedDevice> authorizedDevices = getUserAuthorizedDevices(uid);
        boolean isValidDevice = false;
        if (authorizedDevices.isEmpty()) {
            // 如果没有授权设备，保存本次的设备作为授权设备，并返回。
            saveUserAuthorizedDevices(uid, deviceInfo);
            return true;
        }

        // 如果已经存在授权设备了。
        if ("a".equals(osName)) {
            for (UserAuthorizedDevice device : authorizedDevices) {
                boolean isSameCjjId = cjjId.equals(device.getCjjId());
                if (isSameCjjId) {
                    isValidDevice = true;
                    break;
                }
            }
            // 安卓设备新增androidId校验
            if (configs.getLoginAndroidIdCheckSwitch() == 1 && !isValidDevice) {
                List<String> androidIdsFromDeviceInfo = getAndroidIdsFromDeviceInfo(uid);
                for (String androidId : androidIdsFromDeviceInfo) {
                    if (androidId != null && androidId.equals(deviceInfo.getAndroidId())) {
                        isValidDevice = true;
                        break;
                    }
                }
            }
        } else if ("i".equals(osName)) {
            for (UserAuthorizedDevice device : authorizedDevices) {
                boolean isSameIdfa = deviceInfo.getIdfaUuid() != null && !UserConstants.DEVICE_EMPTY_IDFA
                        .equals(deviceInfo.getIdfaUuid())
                        && deviceInfo.getIdfaUuid().equals(device.getIdfaUuid());
                boolean isSameCjjId = cjjId.equals(device.getCjjId());

                if (isSameIdfa || isSameCjjId) {
                    isValidDevice = true;
                    break;
                }
            }

            if (isValidDevice) {
                // 若是验证的设备，但该 idfa 和 cjjId 组合第一次出现，则也保存
                boolean existTheCombination = false;
                for (UserAuthorizedDevice device : authorizedDevices) {
                    if (deviceInfo.getIdfaUuid() != null && deviceInfo.getIdfaUuid()
                            .equals(device.getIdfaUuid()) && cjjId.equals(device.getCjjId())) {
                        existTheCombination = true;
                        break;
                    }
                }
                if (!existTheCombination) {
                    saveUserAuthorizedDevices(uid, deviceInfo);
                }
            }
        }

        if (!isValidDevice) {
        	/* 在白名单中的手机号不验证设备。原因 "由于华为应用市场的工作人员需要使用还呗提供的账号， 登录还呗App进行体验，
        	但更换设备登录还呗需要进行验证码验证，故申请针对以上两个账户，解除更换设备登录需要验证码的设置，烦请协助处理，感谢。"
        	 */

            List<String> deviceCheckWhitelist = configs.getDeviceCheckWhitelist();
            if (deviceCheckWhitelist != null && deviceCheckWhitelist.size() > 0) {
                User user = userDao.findOneByUid(uid);
                if (user != null) {
                    for (String o : deviceCheckWhitelist) {
                        if (o.equals(user.getMobile())) {
                            isValidDevice = true;
                            break;
                        }
                    }
                }
            }
        }

        return isValidDevice;
    }

    private List<String> getAndroidIdsFromDeviceInfo(String uid) {
        try {
            List<DeviceBo> deviceList = deviceInfoFeignClient.getDeviceList(uid);
            if (CollectionUtils.isNotEmpty(deviceList)) {
                return deviceList.stream().map(DeviceBo::getAndroidId).collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.warn("deviceInfo getDeviceList call error", e);
        }

        return Lists.newArrayList();
    }

    /**
     * 获取认证设备列表
     */
    private List<UserAuthorizedDevice> getUserAuthorizedDevices(String uid) {
        List<UserAuthorizedDevice> authorizedDevices = Lists.newArrayList();
        if (configs.getUserToCustomerSwitch() == 0) {
            // 生产走这里
            authorizedDevices = userAuthorizedDeviceMapper.getUserAuthorizedDevices(uid);
        } else {
            List<UserAuthorizedDeviceBo> verifiedDeviceList = deviceInfoFeignClient.getVerifiedDeviceList(uid);
            if (!CollectionUtils.isEmpty(verifiedDeviceList)) {
                authorizedDevices = verifiedDeviceList.stream().map(this::buildAuthorizedDevices).collect(Collectors.toList());
            }
        }

        return authorizedDevices;
    }

    /**
     * 用户中心拆分，把客户中心得到的信任设备转型
     */
    private UserAuthorizedDevice buildAuthorizedDevices(UserAuthorizedDeviceBo userAuthorizedDeviceBo) {
        UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
        BeanUtils.copyProperties(userAuthorizedDeviceBo, userAuthorizedDevice);
        return userAuthorizedDevice;
    }

    public void saveUserAuthorizedDevices(String uid, DeviceInfo deviceInfo) {

        // 注销用户校验
        closedUserService.validate(uid);

        UserAuthorizedDevice device = new UserAuthorizedDevice();
        device.setUid(uid);
        device.setCjjId(ParameterThreadLocal.getCjjId());
        device.setOsName(ParameterThreadLocal.getOs());
        device.setIdfaUuid(deviceInfo.getIdfaUuid());
        device.setImei(deviceInfo.getImei());
        device.setDeviceModel(deviceInfo.getModel());
        device.setDeviceName(deviceInfo.getUserPhoneName());

        userAuthorizedDeviceMapper.saveUserAuthorizedDevices(device);
    }

    /**
     * 删除授信设备记录
     *
     * @param mobile
     * @param deviceInfo
     */
    public void deleteVerifiedDevice(String mobile, DeviceInfo deviceInfo) {

        User user = userDao.findOneByMobileWithAllStatus(mobile);

        if (user == null) {
            return;
        }

        String cjjId = ParameterThreadLocal.getCjjId();
        if (StringUtils.isBlank(cjjId)) {
            cjjId = deviceInfo.getCjjId();
        }

        String os = ParameterThreadLocal.getOs();
        if (StringUtils.isBlank(os)) {
            os = deviceInfo.getOsName();
        }

        if (configs.getUserToCustomerSwitch() == 1) {
            DeviceBo deviceBo = DeviceBo.builder()
                    .cjjId(cjjId)
                    .osName(os)
                    .idfaUuid(deviceInfo.getIdfaUuid())
                    .imei(deviceInfo.getImei())
                    .build();
            AuthorizedDeviceDelReq authorizedDeviceDelReq = AuthorizedDeviceDelReq.builder()
                    .uid(user.getUid())
                    .deviceInfo(deviceBo)
                    .build();
            deviceInfoFeignClient.deleteVerifiedDevice(authorizedDeviceDelReq);
            return;
        }

        UserAuthorizedDevice authorizedDevice = new UserAuthorizedDevice();
        authorizedDevice.setUid(user.getUid());
        authorizedDevice.setCjjId(cjjId);
        authorizedDevice.setOsName(os);
        authorizedDevice.setIdfaUuid(deviceInfo.getIdfaUuid());
        authorizedDevice.setImei(deviceInfo.getImei());

        userAuthorizedDeviceMapper.deleteAuthorizedDevice(authorizedDevice);
    }

    public void verifyCipherLoginPwd(String uid, String cipherLoginPwd, Integer skVersion) {
        LoginPasswordReq pwdReq = new LoginPasswordReq();
        pwdReq.setUid(uid);
        pwdReq.setCipherLoginPwd(cipherLoginPwd);
        pwdReq.setSkVersion(skVersion);
        //securityserviceFeignDelegator.verifyLoginPassword(pwdReq);
        loginPasswordService.verifyLoginPassword(pwdReq);
    }

    /**
     * 验证登录密码
     *
     * @param c
     * @param token
     * @return
     */
    public User verifyLoginPwd(String c, String token) throws GeneralSecurityException {
        DecryptReq req = new DecryptReq();
        req.setC(c);
        req.setToken(token);
        DecryptedResp decrypted = securityserviceFeignDelegator.decrypt(req);

        JSONObject reqInJson = JSON.parseObject(decrypted.getPlainRequest());
        String mobile = reqInJson.getString("mobile");
        String cipherLoginPwd = reqInJson.getString("cipherLoginPwd");

        User user = userDao.findOneByMobileWithAllStatus(mobile);
        if (user == null) {
            throw new CjjClientException(2002, "密码错误，剩余尝试次数4次", "{\"errorTimes\":1,\"uid\":\"" + UUID.randomUUID().toString() + "\"}");
        } else if (user.getStatus() != null && user.getStatus() == Meta.Status.CLOSED) {
            if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL, "mobile:" + mobile);
            } else {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED, "mobile:" + mobile);
            }
        }

        String uid = user.getUid();

        try {
            LoginPasswordReq pwdReq = new LoginPasswordReq();
            pwdReq.setCipherLoginPwd(cipherLoginPwd);
            pwdReq.setSkVersion(decrypted.getSkVersion());
            pwdReq.setUid(uid);
            // securityserviceFeignDelegator.verifyLoginPassword(pwdReq);
            loginPasswordService.verifyLoginPassword(pwdReq);
        } catch (HttpClientException e) {
            // 密码不存在，兼容securityservice没有同步passplus密码的问题
            JSONObject errorJson = JSON.parseObject(e.getErrorBody());
            Integer code = errorJson.getInteger(CODE);
            if (code != null && USER_PASSWORD_EMPTY.equals(code)) {
                passplusVerifyPassword(uid, cipherLoginPwd, errorJson);
            } else {
                throw e;
            }
        }

        return user;
    }

    /**
     * passplus 密码校验
     *
     * @param uid            用户id
     * @param cipherLoginPwd 登录密文
     */
    private void passplusVerifyPassword(String uid, String cipherLoginPwd, JSONObject errorJson) {
        Integer code = errorJson.getInteger(CODE);
        String messaage = errorJson.getString(MESSAGE);
        PasswordVerificationResp passwordVerifyResult;
        try {
            PasswordReq passwordReq = new PasswordReq();
            passwordReq.setBizId(uid);
            passwordReq.setPassword(cipherLoginPwd);
            passwordReq.setPasswordType("LOGIN");
            passwordVerifyResult = passplusServiceFeignClient.verifyPassword(passwordReq);
        } catch (Exception e) {
            log.warn("验证登录密码错误，r_i:{}", ParameterThreadLocal.getRequestId(), e);
            throw new CjjClientException(code, messaage);
        }

        if (passwordVerifyResult == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT, ErrorMsgs.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT);
        }

        if (!passwordVerifyResult.isValid()) {
            if (passwordVerifyResult.getCode() == ErrorResponseConstants.PASSWORD_NOT_EXISTS_ERROR_CODE) {
                throw new CjjClientException(code, messaage);
            } else {
                throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT, ErrorMsgs.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT);
            }
        }
    }

    /**
     * 校验是否为新流程注册用户
     * 新流程用户走老流程逻辑
     *
     * @param mobile
     */
    private MobileNextResp checkNewLoginUserAndProcess(String mobile, Meta.MobileNextBizType bizType) {
        if (configs.getNewLoginCheckSwitch() == 0) {
            return null;
        }

        User user = userDao.findOneByMobileWithAllStatus(mobile);
        if (user == null) {
            return null;
        }

        if (configs.getUserNewLoginOldProcessSwitch() == 0) {
            // 老APP，登陆老流程
            try {
                // 设置密码不校验
                PasswordSetResp passwordSetResp = passplusServiceFeignClient.checkIfSet(user.getUid(), "LOGIN");
                if (passwordSetResp != null) {
                    if (passwordSetResp.isSet()) {
                        return null;
                    }

                    SafeCheckReq safeCheckReq = new SafeCheckReq();
                    safeCheckReq.setFirstScene("LOGIN");
                    safeCheckReq.setSecondScene("PWD_LOGIN");
                    safeCheckReq.setUid(user.getUid());
                    safeCheckReq.setCjjId(ParameterThreadLocal.getCjjId());
                    safeCheckReq.setAppVersion(String.valueOf(ParameterThreadLocal.getIv()));
                    safeCheckReq.setRequestIp(ParameterThreadLocal.getRemoteAddr());

                    SafeCheckResp safeCheckResp = riskbizcoreFeignClient.safeCheckReq(safeCheckReq);
                    if (safeCheckResp != null && StringUtils.isNotBlank(safeCheckResp.getActionCode())) {
                        if ("A".equals(safeCheckResp.getActionCode())) {
                            throw new CjjClientException(ErrorCodes.ERR_NEW_LOGIN_PROCESS, ErrorMsgs.ERR_NEW_LOGIN_PROCESS);
                        }
                    }
                }
            } catch (CjjClientException e) {
                log.warn("新登陆流程用户校验失败，跳过：{},{}", JSON.toJSONString(user), ParameterThreadLocal.getRequestId(), e);
                if (e.getCode() == ErrorCodes.ERR_NEW_LOGIN_PROCESS) {
                    throw e;
                }
            } catch (Exception e) {
                log.warn("新登陆流程用户校验失败，跳过：{},{}", JSON.toJSONString(user), ParameterThreadLocal.getRequestId(), e);
            }
        }

        return null;
    }

    public UserVo trustedLogin(String mobile, String trustToken, DeviceInfo deviceInfo, TraceBo traceBo)
            throws GeneralSecurityException, IOException {
        User user = userDao.findOneByMobileWithAllStatus(mobile);
        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_VERIFY_TRUST_TOKEN_FAILED,
                    ErrorMsgs.ERR_VERIFY_TRUST_TOKEN_FAILED);
        } else if (user.getStatus() != null && user.getStatus() == Meta.Status.CLOSED) {
            if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL, "mobile:" + mobile);
            } else {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED, "mobile:" + mobile);
            }
        }
        String uid = user.getUid();

        // Map<String, Object> loginPwdLockedInfo = securityserviceFeignDelegator.getLoginPwdLockedInfo(uid);
        Map<String, Object> loginPwdLockedInfo = loginPasswordService.getLoginPwdLockedInfo(uid);
        int lockStatus = (int) loginPwdLockedInfo.get("lockStatus");
        if (lockStatus == 1) {
            // to be unlocked
            throw new CjjClientException(ErrorCodes.ERR_LOGINPWD_TOBE_UNLOCKED, ErrorMsgs.ERR_LOGINPWD_TOBE_UNLOCKED);
        } else if (lockStatus == 2) {
            // locked
            throw new CjjClientException(ErrorCodes.ERR_LOGINPWD_LOCKED, (String) loginPwdLockedInfo.get("lockMsg"));
        }

        if (configs.getVerifySignFlag() == 1) {
            securityserviceDelegator.verifySign("/clientface/f/user/trustedLogin");
        } else {
            String tokenPlain = new String(TripleDesUtils.decrypt(Base64Utils.decodeBase64(trustToken),
                    Base64Utils.decodeBase64(configs.getTrustTokenPwd())), GlobalConstants.DEFAULT_CHARSET);
            String[] tokenParts = tokenPlain.split("#");
            if (!uid.equals(tokenParts[0])) {
                throw new CjjClientException(ErrorCodes.ERR_VERIFY_TRUST_TOKEN_FAILED,
                        ErrorMsgs.ERR_VERIFY_TRUST_TOKEN_FAILED);
            }

            if (configs.getVerifyTrustTokenTimeout() == 1) {
                // 判断token是否过期
                if (System.currentTimeMillis() - Long.valueOf(tokenParts[1]) > 24 * 3600 * 1000 * configs
                        .getUserTokenTimeoutDays()) {
                    throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE,
                            GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
                }
            }
        }

        return processLogin(user, deviceInfo, false, traceBo);
    }

    /**
     * 生成jwtSessionId
     *
     * @param uid     用户id
     * @param appName app名称
     * @return 生成的jwt（灰度外，生成的是uuid）
     */
    private String jwtSessionId(String uid, String appName) {
        // 长session已经开启，并且生成jwt的开关已经开启，才允许sessionId用jwt来生成
        if (Objects.equals(switchConfig.getGenerateJwtAsSessionId(), 1) && !longSessionClose(uid, appName)) {
            try {
                SecretKeyInfo secretAppToken = secretKeyClient.getSecretKeyInfo("SECRET_APP_TOKEN", null, true);
                String jwtSessionId = generateToken(secretAppToken.getVersion().toString(), secretAppToken.getKeyProperties().getPrivateKey(), uid, appName);
                if (jwtSessionId.length() > configs.getJwtSessionSizeLimit()) {
                    log.error("生成的jwtSession的长度大于数据库长度，默认返回uuid");
                    return UUID.randomUUID().toString();
                } else {
                    return jwtSessionId;
                }
            } catch (Exception e) {
                log.error("生成jwtSession失败，默认返回uuid");
                return UUID.randomUUID().toString();
            }
        } else {
            return UUID.randomUUID().toString();
        }
    }

    /**
     * 生成 jwt
     *
     * @param sVer          rsa密钥版本
     * @param privateKeyStr rsa私钥字符串
     * @param uid           用户id
     * @param appName       app名称
     * @return 生成的jwt
     */
    private String generateToken(String sVer, String privateKeyStr, String uid, String appName) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyStr);
            PKCS8EncodedKeySpec privateKeySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            RSAPrivateKey rsaPrivateKey = (RSAPrivateKey) keyFactory.generatePrivate(privateKeySpec);

            // 使用RSA256算法创建Algorithm对象
            Algorithm algorithm = Algorithm.RSA256(null, rsaPrivateKey);

            // 当前时间
            Date currentTime = new Date();
            // 过期时间
            Date expiresAt = DateUtils.addMinutes(new Date(), configs.getShortSessionTimeout());

            // 生成JWT Token
            return JWT.create()
                    .withJWTId(UUID.randomUUID().toString())
                    .withIssuer("user")
                    .withIssuedAt(currentTime)
                    .withExpiresAt(expiresAt)

                    // 负载
                    .withClaim("jti", UUID.randomUUID().toString()) // uuid JWT Token的唯一标识。
                    .withClaim("iss", "user")   // 签发方
                    .withClaim("iat", currentTime) // 签发时间
                    .withClaim("exp", expiresAt) // 过期时间
                    .withClaim("appName", appName) // app名称
                    .withClaim("uid", uid) // app名称
                    .withClaim("sVer", sVer) // 签名密钥的版本

                    .sign(algorithm);
        } catch (Exception e) {
            log.error("token生成失败", e);
            throw new CjjServerException(422, "token生成失败");
        }
    }

    /**
     * 生成sessionId，并存入session表中
     *
     * @param uid 用户id
     * @return session字符串
     */
    public String generateSessionId(String uid) {
        Session session = new Session();
        String appName = ParameterThreadLocal.getRequestChannel();
        if (appName == null) {
            appName = "hb"; // 临时解决方案，拿铁不会传递空值，但是老还呗版本有可能
        }
        // 生成sessionId字符串
        String sessionId = jwtSessionId(uid, appName);
        session.setAppName(appName);
        session.setSessionId(sessionId);
        session.setUid(uid);
        session.setDeviceId(ParameterThreadLocal.getCjjId());

        if (isWhiteListAccount(uid, appName)) {
            log.info("命中APP[{}]白名单账户：{}", appName, uid);
            // 白名单账户不更新 SessionId，同一用户保持唯一
            sessionMapper.saveOrUpdateSessionButNotUpdateSessionId(session);
            Session sessionInDb = sessionMapper.findSessionByUidAndAppName(uid, appName);
            if (Objects.nonNull(sessionInDb) && StringUtils.isNotBlank(sessionInDb.getSessionId())) {
                sessionId = sessionInDb.getSessionId();
            } else {
                log.warn("命中APP[{}]白名单账户：{}，sessionId为空！", appName, uid);
            }
        } else {
            // 重新生成sessionId，并且换设备了（长换短，不会换设备），认为是异设备登录。
            userOtherDeviceLoginService.userOtherDeviceLogin(uid, appName, session);
            sessionMapper.saveSession(session);
            log.warn("短session保存成功：uid：{} , appName:{} , newSessionId :{} , cjjid:{}", uid, appName, sessionId, ParameterThreadLocal.getCjjId());
        }
        return sessionId;
    }

    public String generateLongSessionId(String uid, TraceBo traceBo) {
        String sessionId = UUID.randomUUID().toString();
        String appName = ParameterThreadLocal.getRequestChannel();
        if (appName == null) {
            appName = "hb"; // 临时解决方案，拿铁不会传递空值，但是老还呗版本有可能
        }
        LongSession longSession = new LongSession();
        longSession.setSessionId(sessionId);
        longSession.setPreSessionId(sessionId);
        longSession.setDeviceId(ParameterThreadLocal.getCjjId());
        longSession.setUid(uid);
        longSession.setAppName(appName);

        if (isWhiteListAccount(uid, appName)) {
            log.info("LongSession命中APP[{}]白名单账户：{}", appName, uid);
            // 白名单账户不更新 SessionId，同一用户保持唯一
            longSessionMapper.saveOrUpdateSessionButNotUpdateSessionId(longSession);
            LongSession sessionInDb = longSessionMapper.selectByUidAndAppName(uid, appName);
            if (Objects.nonNull(sessionInDb) && StringUtils.isNotBlank(sessionInDb.getSessionId())) {
                sessionId = sessionInDb.getSessionId();
            } else {
                log.warn("命中APP[{}]白名单账户：{}，sessionId为空！", appName, uid);
            }
        } else {
            longSessionMapper.saveSession(longSession);
            // 生成session服务端埋点
            sendCreateSessionTrackingMessage(uid, new Date(), traceBo);
            log.warn("长session保存成功：uid：{} , appName:{} , newSessionId :{} , cjjid:{}", uid, appName, sessionId, ParameterThreadLocal.getCjjId());
        }
        return sessionId;
    }

    /**
     * 生成session服务端埋点
     *
     * @param uid       uid
     * @param createdAt createdAt
     * @param traceBo   traceBo
     */
    private void sendCreateSessionTrackingMessage(String uid, Date createdAt, TraceBo traceBo) {
        try {
            if (traceBo == null) {
                return;
            }
            if (Objects.equals(switchConfig.getServerTracking(), 0)) {
                return;
            }
            UserRegistry oneByUid = null;
            UserLoginRecord firstLoginByUid = null;
            if (StringUtils.isNotBlank(uid)) {
                oneByUid = userRegistryDao.getOneByUid(uid);
                firstLoginByUid = userLoginRecordMapper.getFirstLoginByUid(uid);
            }
            TrackingMessage trackingMessage = TrackingMessage.builder()
                    .bizActionCode("user_login_session_createSession")
                    .eventCode(TrackingEventCode.USER_SERVER_SESSION_CREATESESSION)
                    .eventVersion(1)
                    .bizBehaviorId(traceBo.getBizBehaviorId())
                    .uid(uid)
                    .cjjId(ParameterThreadLocal.getCjjId())
                    .ext1(oneByUid == null ? null : oneByUid.getMobile())
                    .ext2(uid)
                    .ext3(ParameterThreadLocal.getRequestChannel())
                    .ext4(ParameterThreadLocal.getCjjId())
                    .ext5(traceBo.getLoginType())
                    .ext6(firstLoginByUid == null ? null : firstLoginByUid.getCreatedAt().getTime() + "")
                    .eventHierarchy(TrackingHierarchy.SERVER)
                    .eventTime(createdAt == null ? new Date().getTime() : createdAt.getTime())
                    .build();
            trackingProducer.sendAsync(trackingMessage);
        } catch (Exception e) {
            log.info("上报服务端埋点异常", e);
        }
    }


    /**
     * 判断是否是白名单账户
     *
     * @param uid
     * @param appName
     * @return
     */
    private boolean isWhiteListAccount(String uid, String appName) {
        WhiteListAccountConfig config = configs.getWhiteListAccountConfig();
        return config.getAppSet().contains(appName)
                && config.getUidSet().contains(uid);
    }

    /**
     * 登出
     *
     * @param uid
     */
    public void logout(String uid) {
        // 记录session失效原因
        sessionExpireReasonService.logOut(uid, ParameterThreadLocal.getRequestChannel());
        if (Objects.equals(switchConfig.getUpdateUserProfileCheckSession(), 1)) {
            try {
                verifySession(uid, ParameterThreadLocal.getSessionId());
            } catch (Exception e) {
                log.info("退出登录时session验证失败", e);
                return;
            }
        }
        // 发送退出登录事件
        logoutEventService.sendLogOutEvent(uid, ParameterThreadLocal.getRequestChannel());

        Session session = new Session();
        session.setAppName(ParameterThreadLocal.getRequestChannel());
        session.setUid(uid);
        sessionMapper.deleteSession(session);
        longSessionMapper.deleteByUidAndAppName(uid, ParameterThreadLocal.getRequestChannel());
    }


    /**
     * by渠道退出登录
     *
     * @param uid
     * @param channel
     */
    public void logout(String uid, String channel) {
        // 发送退出登录事件
        logoutEventService.sendLogOutEvent(uid, channel);
        sessionExpireReasonService.forcedLogOut(uid, channel);

        Session session = new Session();
        session.setAppName(channel);
        session.setUid(uid);
        sessionMapper.deleteSession(session);
        longSessionMapper.deleteByUidAndAppName(uid, channel);
    }


    /**
     * 登出
     *
     * @param uid
     */
    public void logoutAll(String uid) {
        // 发送退出登录事件
        logoutEventService.sendLogOutEvent(uid);
        sessionExpireReasonService.logOutAll(uid);
        sessionMapper.deleteSessionByUid(uid);
        longSessionMapper.deleteByUid(uid);
    }

    /**
     * 更新用户个人信息（头像、签名或昵称）。
     *
     * @param uid
     * @param nickname
     * @param signature
     * @param avatar
     */
    @Transactional
    public void updateUserProfile(String uid, String nickname, String signature, String avatar,
                                  Integer brPaySetFlag, String email, String biometricType) {

        if (Objects.equals(switchConfig.getUpdateUserProfileCheckSession(), 1)) {
            verifySession(uid, ParameterThreadLocal.getSessionId());
        }

        if (StringUtils.isNotBlank(nickname) && sensitiveWordsLookupService.isSensitiveWordContained(nickname)) {
            throw new CjjClientException(ErrorCodes.ERR_NICKNAME_NOT_ALLOWED, ErrorMsgs.ERR_NICKNAME_NOT_ALLOWED);
        }

        User user = new User();
        user.setUid(uid);
        user.setNickname(nickname);
        user.setSignature(signature);
        user.setAvatar(avatar);

        if (StringUtils.isNotBlank(email)) {
            mailRuleCheck(email, uid);
            user.setEmail(email);
            // 更新个人中心邮箱
            List<UserApplyInfoResp> userApplyInfo = customerDelegator.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());

            if (CollectionUtils.isNotEmpty(userApplyInfo)) {
                if (Objects.equals(configs.getOldCustomeOffline(), 1)) {
                    CustomerUpdateReq req = new CustomerUpdateReq();
                    req.setUid(uid);
                    req.setScene(SceneEnum.MY_PAGE_MODIFY);
                    req.setBizSerial(UUID.randomUUID().toString());
                    req.setChannel(ParameterThreadLocal.getRequestChannel());
                    req.setEmail(email);
                    log.info("更新邮箱走新客户中心：{}", JSONObject.toJSONString(req));
                    customerFeignClientProxy.updateCommonInfo(req);
                } else {
                    log.info("更新邮箱走老客户中心");
                    // needCheckEmail 为false，因为已经检查过了。
                    personasFeignClient.saveUserApplyInfo(UserApplyInfoSaveReq.builder().uid(uid).email(email).needCheckEmail(false).build());
                }
            }
        }
        if (Objects.nonNull(brPaySetFlag)) {
            user.setBrPaySetFlag(brPaySetFlag);
            // 开启生物支付的时候，需要签协议
            if (Objects.equals(brPaySetFlag, 1)) {

                if (Objects.equals(configs.getEsignEnable(), 0)) {
                    //灰度，稳定后要删掉。
                    sendBrPayContractSignMsgOld(uid, biometricType);
                } else {
                    sendBrPayContractSignMsg(uid, biometricType);
                }

            }
        }
        if (!StringUtils.isAllEmpty(user.getAvatar(), user.getNickname(), user.getSignature())) {
            userDao.updateUserProfile(user);
        }
        userExtendInfoService.saveOrUpdateUserExtendInfo(user);
    }

    private void mailRuleCheck(String email, String uid) {
//        String emailRegex = configs.getEmailRegex();
//        if (!email.matches(emailRegex)) {
//            throw new CjjClientException(422, "请输入本人正确的邮箱信息");
//        }
        MailRuleCheckReq req = new MailRuleCheckReq();
        req.setScene("UPDATE_PERSONAL_INFORMATION");
        req.setMail(email);
        if (Objects.equals(switchConfig.getReadCustomer(), 1)) {
            log.info("mailRuleCheck调用新客户中心");
            customerOpenApiFeignClientProxy.mailRuleCheck(req, uid);
        } else {
            log.info("mailRuleCheck调用老客户中心");
            personasFeignClient.mailRuleCheck(req);
        }
    }

    public void updateEmail(UserProfileForm userProfileForm) {
        User user = new User();
        user.setUid(userProfileForm.getUid());
        user.setEmail(userProfileForm.getEmail());
        userExtendInfoService.saveOrUpdateUserExtendInfo(user);
    }


    private void sendBrPayContractSignMsg(String uid, String biometricType) {
        List<UserApplyInfoResp> res = customerDelegator.getUserApplyInfo(UserApplyInfoReq.builder().uid(uid).build());

        if (Objects.isNull(res) || res.isEmpty()) {
            log.warn("签署生物支付时，用户信息不存在：{}", uid);
            return;
        }
        if (StringUtils.isAnyBlank(res.get(0).getName(), res.get(0).getIdentificationNo())) {
            log.warn("签署生物支付时，用户姓名或者身份证不存在：{}", uid);
            return;
        }
        biometricType = StringUtils.isBlank(biometricType) ? UserProfileForm.BIOMETRIC_TYPE_FINGERPRINT : biometricType;
        String sceneCode = configs.getEsignSceneMap().get(biometricType);

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        Map<String, String> param = request.getParameterMap().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> (e.getValue() != null && e.getValue().length > 0) ? e.getValue()[0] : ""));
        String fromApp = contractMappingRuleFeignClient.fromAppMapping(param);

        TemplateByStaticMappingRuleForm rules = new TemplateByStaticMappingRuleForm();
        rules.setSceneCode(sceneCode);
        rules.setFromApp(fromApp);
        List<SceneTemplateResp> sceneTemplateResps = esignFeignDelegator.queryTemplatesByStaticMappingRule(rules);
        if (sceneTemplateResps.isEmpty()) {
            log.warn("签署生物支付时，{}:对应的协议code不存在。", biometricType);
            return;
        }

        List<EsignMsg> esignMsgs = sceneTemplateResps.stream().map(sceneTemplateResp -> {
            EsignMsg esignMsg = new EsignMsg();
            esignMsg.setRepair("true");
            esignMsg.setBorrowerUid(uid);
            esignMsg.setBizSerial(uid);
            esignMsg.setTemplateCode(sceneTemplateResp.getTemplateCode());
            esignMsg.getParam().put("signDay", DateUtil.convert2Str(new Date(), "yyyy年MM月dd日"));
            esignMsg.getParam().put("userName", res.get(0).getName());
            esignMsg.getParam().put("userIdNo", res.get(0).getIdentificationNo());
            esignMsg.getParam().put("userMobile", res.get(0).getMobile());
            return esignMsg;
        }).collect(Collectors.toList());
        userEventsProducer.sendEsignMsgs(esignMsgs);
    }


    @Deprecated
    private void sendBrPayContractSignMsgOld(String uid, String biometricType) {

        CustomerInfoRes res = personasFeignClient.queryCustomerInfo(CustomerInfoReq.builder().uid(uid).build());
        if (Objects.isNull(res)) {
            log.warn("签署生物支付时，用户信息不存在：{}", uid);
            return;
        }

        if (StringUtils.isAnyBlank(res.getName(), res.getIdentificationNo())) {
            log.warn("签署生物支付时，用户姓名或者身份证不存在：{}", uid);
            return;
        }


        Map<String, String> codeMap = configs.getUserBrPayContractTemplateCodeMap();
        biometricType = StringUtils.isBlank(biometricType) ? UserProfileForm.BIOMETRIC_TYPE_FINGERPRINT : biometricType;
        String codes = codeMap.get(biometricType);

        if (StringUtils.isBlank(codes)) {
            log.warn("签署生物支付时，{}:对应的协议code不存在。", biometricType);
            return;
        }

        List<EsignMsg> esignMsgs = Arrays.stream(codes.split(",")).map(code -> {
            EsignMsg esignMsg = new EsignMsg();
            esignMsg.setRepair("true");
            esignMsg.setBorrowerUid(uid);
            esignMsg.setBizSerial(uid);
            esignMsg.setTemplateCode(code);
            esignMsg.getParam().put("signDay", DateUtil.convert2Str(new Date(), "yyyy年MM月dd日"));
            esignMsg.getParam().put("userName", res.getName());
            esignMsg.getParam().put("userIdNo", res.getIdentificationNo());
            esignMsg.getParam().put("userMobile", res.getMobile());
            return esignMsg;
        }).collect(Collectors.toList());

        userEventsProducer.sendEsignMsgs(esignMsgs);
    }

    public void updateUserProfileNoToken(String uid, String nickname, String signature, String avatar) {
        if (StringUtils.isBlank(uid)) {
            return;
        }
        if (StringUtils.isBlank(nickname) && StringUtils.isBlank(signature) && StringUtils.isBlank(avatar)) {
            return;
        }

        if (StringUtils.isNotBlank(nickname) && sensitiveWordsLookupService.isSensitiveWordContained(nickname)) {
            throw new CjjClientException(ErrorCodes.ERR_NICKNAME_NOT_ALLOWED, ErrorMsgs.ERR_NICKNAME_NOT_ALLOWED);
        }

        User user = new User();
        user.setUid(uid);
        user.setNickname(nickname);
        user.setSignature(signature);
        user.setAvatar(avatar);
        userDao.updateUserProfile(user);
    }

    /**
     * 获取用户基本信息
     *
     * @param uid
     * @param userToken
     */
    @Transactional(isolation = Isolation.READ_UNCOMMITTED, readOnly = true)
    public Map<String, Object> getUserBasic(String uid, String userToken) {
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(ErrorCodes.ERR_UID_IS_NULL, "uid 不能为空", "uid 不能为空");
        }

        // 系统用户不需要验证token
        if (systemUserToken == null || !systemUserToken.equals(userToken)) {
            verifyUserToken(uid, userToken);
        }

        User user = userDao.getUserBasic(uid);

        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "uid:" + uid);
        }

        Map<String, Object> userBasicMap = Maps.newHashMap();
        userBasicMap.put("uid", user.getUid());
        userBasicMap.put("mobile", MobileUtil.mobileRemoveSuffix(user.getMobile()));
        userBasicMap.put("status", user.getStatus() == null ? null : user.getStatus().name());
        userBasicMap.put("userAvailable", StatusAvailableUtil.userStatusIsAvailable(user.getStatus()));
        userBasicMap.put("nickname", user.getNickname());
        userBasicMap.put("avatar", user.getAvatar());
        userBasicMap.put("signature", user.getSignature());
        userBasicMap.put("email", "邮箱");
        return userBasicMap;
    }

    /**
     * 生成用户登录token
     *
     * @return
     * @throws GeneralSecurityException
     */
    private String generateUserToken(String uid) throws GeneralSecurityException {
        String tokenPlain = StringUtils.join(uid + "#" + new Date().getTime());
        return Base64Utils
                .encodeBase64URLSafeString(TripleDesUtils.encrypt(tokenPlain.getBytes(GlobalConstants.DEFAULT_CHARSET),
                        Base64Utils.decodeBase64(getUserTokenPwd())));
    }

    /**
     * 生成指纹／手势登录token
     *
     * @return
     * @throws GeneralSecurityException
     */
    private String generateTrustToken(String uid) throws GeneralSecurityException {
        String tokenPlain = StringUtils.join(uid + "#" + new Date().getTime());
        return Base64Utils
                .encodeBase64URLSafeString(TripleDesUtils.encrypt(tokenPlain.getBytes(GlobalConstants.DEFAULT_CHARSET),
                        Base64Utils.decodeBase64(configs.getTrustTokenPwd())));
    }

    /**
     * 验证用户登录token，暂时不验证超时
     * @param uid uid
     * @param userToken token
     * @throws CjjClientException 异常
     */
    public void verifyUserToken(String uid, String userToken) throws CjjClientException {
        // 解密，并验证token中的uid和传入的uid是否一致。
        String[] tokenParts = decryptAndVerify(uid, userToken);

        // 注销用户校验
        closedUserService.validate(uid);

        if (configs.getVerifyUserTokenTimeout() == 1) {
            // 判断token是否过期
            if (System.currentTimeMillis() - Long.valueOf(tokenParts[1]) > 24 * 3600 * 1000 * configs
                    .getUserTokenTimeoutDays()) {
                throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE,
                        GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
            }
        }

    }

    /**
     * 解密，并验证token中的uid和传入的uid是否一致。
     * @param uid uid
     * @param userToken token
     * @return token中的内容
     */
    @NotNull
    public String[] decryptAndVerify(String uid, String userToken) {
        String tokenPlain;
        try {
            tokenPlain = new String(TripleDesUtils.decrypt(Base64Utils.decodeBase64(userToken),
                    Base64Utils.decodeBase64(getUserTokenPwd())), GlobalConstants.DEFAULT_CHARSET);
        } catch (Exception e) {
            throw new CjjClientException(ErrorCodes.ERR_VERIFY_USER_TOKEN_FAILED,
                    ErrorMsgs.ERR_VERIFY_USER_TOKEN_FAILED, e);
        }

        String[] tokenParts = tokenPlain.split("#");

        if (!uid.equals(tokenParts[0])) {
            throw new CjjClientException(ErrorCodes.ERR_VERIFY_USER_TOKEN_FAILED,
                    ErrorMsgs.ERR_VERIFY_USER_TOKEN_FAILED);
        }
        return tokenParts;
    }

    /**
     * 获取userToken加密秘钥
     *
     * @return
     */
    private String getUserTokenPwd() {
        if (configs.getUserTokenPwdKmsSwitch() == 0) {
            return configs.getUserTokenPwd();
        }
        return credentialsClient.getCredentials("USER_TOKEN_PWD_CODE");
    }

    /**
     * 根据客户端的版本号、灰度开关，判断是否需要开启长session。
     *
     * @return
     */
    private boolean longSessionClose(String uid, String appName) {
        if (StringUtils.isBlank(uid)) {
            uid = ParameterThreadLocal.getUid();
        }

        if (StringUtils.isBlank(appName)) {
            appName = ParameterThreadLocal.getRequestChannel();
        }

        Integer longSessionSwitch = switchConfig.getLongSessionSwitch();
        boolean longSessionClose = longSessionSwitch.equals(0)
                || appName == null
                || configs.getLongSessionInnerAppVersion().get(appName) == null
                || ParameterThreadLocal.getIv() == null
                || ParameterThreadLocal.getIv() < configs.getLongSessionInnerAppVersion().get(appName);
        log.info("longSessionClose:{} ,longSessionSwitch:{} , appVersion:{} ,appName:{} ,uid:{}"
                , longSessionClose
                , longSessionSwitch
                , ParameterThreadLocal.getIv()
                , appName
                , uid);
        return longSessionClose;
    }

    /**
     * 验证session
     *
     * @param uid
     * @param sessionId
     */
    public void verifySession(String uid, String sessionId) {
        // 注销用户校验
        closedUserService.validate(uid);

        if (configs.getPermanentSessionEnable() == 1
                && StringUtils.isNotBlank(configs.getPermanentSession())
                && Objects.equals(sessionId, configs.getPermanentSession())) {
            //开启了永久session，并且是永久session。
            return;
        }

        Session session = new Session();
        String appName = ParameterThreadLocal.getRequestChannel();
        if (appName == null) {
            appName = "hb"; // 临时解决方案，拿铁不会传递空值，但是老还呗版本有可能
        }
        session.setAppName(appName);
        session.setUid(StringUtils.defaultIfBlank(uid, ParameterThreadLocal.getUid()));
        session.setSessionId(StringUtils.defaultIfBlank(sessionId, ParameterThreadLocal.getSessionId()));
        log.warn("verifySession 入参：{}， {}", session.getUid(), session.getAppName());
        Session sessionInDb = sessionMapper.findSessionByUidAndAppName(session.getUid(), session.getAppName());
        if (sessionInDb != null) {
            log.warn("verifySession 查询到的session：{} ，{} ,{}", sessionInDb.getSessionId(), cn.hutool.core.date.DateUtil.formatDate(sessionInDb.getUpdatedAt()), sessionInDb.getDeviceId());
        }
        boolean longSessionClose = longSessionClose(uid, appName);
        Integer timeOut;
        int errorCode;
        String errorMessage;
        if (longSessionClose) {
            //老逻辑
            timeOut = configs.getSessionTimeout();
            errorCode = cn.caijiajia.framework.global.GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE;
            errorMessage = cn.caijiajia.framework.global.GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE;
        } else {
            //新逻辑
            timeOut = configs.getShortSessionTimeout();
            errorCode = cn.caijiajia.framework.global.GlobalErrorResponseConstants.SHORT_SESSION_TIMEOUT_ERROR_CODE;
            errorMessage = cn.caijiajia.framework.global.GlobalErrorResponseConstants.SHORT_SESSION_TIMEOUT_ERROR_MESSAGE;
        }

        // 异设备登录
        if (sessionInDb != null
                && !StringUtils.isAnyBlank(sessionInDb.getDeviceId(), ParameterThreadLocal.getCjjId())
                && !Objects.equals(sessionInDb.getDeviceId(), ParameterThreadLocal.getCjjId())
                && !new Date().after(DateUtils.addMinutes(sessionInDb.getUpdatedAt(), timeOut))) {

            VerifySessionMessageConfig sessionConfig = configs.getVerifySessionMessageConfig();

            // 排除特殊场景的设备ID
            if (sessionConfig.isEnabled()
                    && !sessionConfig.getDiffDeviceExcludeCjjIds().contains(ParameterThreadLocal.getCjjId())) {
                // 您的账号于5月6日12时05分在iPhoneX上登录
                String dateStr = DateUtil.convert2Str(sessionInDb.getUpdatedAt(), sessionConfig.getDiffDeviceSessionDateFormat());
                String deviceName = getDeviceName(sessionInDb.getDeviceId());
                String message = sessionConfig.getDiffDeviceSessionMessage()
                        .replace("{date}", dateStr)
                        .replace("{deviceName}", StringUtils.defaultIfBlank(deviceName, sessionConfig.getDefaultDeviceName()));
                throw new CjjClientException(cn.caijiajia.framework.global.GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, message);
            }
        }

        if (sessionInDb == null || !sessionInDb.getSessionId().equalsIgnoreCase(sessionId)
                || new Date().after(DateUtils.addMinutes(sessionInDb.getUpdatedAt(), timeOut))) {
            VerifySessionMessageConfig sessionConfig = configs.getVerifySessionMessageConfig();
            if (sessionInDb == null) {
                // 如果session为空，可以认为是退出登录了，直接返回1006。
                throw new CjjClientException(cn.caijiajia.framework.global.GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE,
                        StringUtils.defaultString(sessionConfig.getDefaultMessage(), errorMessage));
            } else {

                if (Objects.equals(ParameterThreadLocal.getRequester(), "customersystem") && Objects.equals(configs.getCustomSystemVerifySession(), 1)) {
                    // 客服系统请求时，特殊处理
                    if (errorCode == 1007) {
                        //获取到长session。
                        LongSession longSession = longSessionMapper.selectByUidAndAppName(session.getUid(), session.getAppName());
                        if (longSession != null && new Date().before(DateUtils.addMinutes(longSession.getUpdatedAt(), configs.getLongSessionTimeout()))) {
                            log.info("客服系统访问，短session过期，长session没有过期");
                            return;
                        } else {
                            // 返回1006
                            throw new CjjClientException(1006,
                                    StringUtils.defaultString(sessionConfig.getDefaultMessage(), errorMessage));
                        }
                    } else {
                        // 返回1006
                        throw new CjjClientException(1006,
                                StringUtils.defaultString(sessionConfig.getDefaultMessage(), errorMessage));
                    }
                }

                throw new CjjClientException(errorCode,
                        StringUtils.defaultString(sessionConfig.getDefaultMessage(), errorMessage));
            }
        }

        if (longSessionClose) {
            if (new Date().after(DateUtils.addMinutes(sessionInDb.getUpdatedAt(), configs.getSessionTimeout() / 2))) {
                log.info("session过期过半，刷新session");
                sessionMapper.updateSession(session.getUid(), session.getAppName(), session.getSessionId(),
                        configs.getSessionTimeout());
            }
        } else {
            //更新长session的过期时间。
            //短session，不用更新。让他走用长session换短session的逻辑。
            log.info("longsession过期过半，刷新longsession");
            LongSession longSession = longSessionMapper.selectByUidAndAppName(uid, appName);
            if (longSession != null && new Date().after(DateUtils.addMinutes(longSession.getUpdatedAt(), configs.getLongSessionTimeout() / 2))) {
                longSessionMapper.updateUpdatedAtByUidAndAppName(uid, appName);
            }

        }

        // 验证成功后记录IP聚集数据到Redis
        try {
            String clientIp = ParameterThreadLocal.getRemoteAddr();
            String effectiveUid = StringUtils.defaultIfBlank(uid, ParameterThreadLocal.getUid());
            if (StringUtils.isNotBlank(effectiveUid) && StringUtils.isNotBlank(clientIp)) {
                ipAggregationService.recordUserLoginAsync(effectiveUid, clientIp);
            }
        } catch (Exception e) {
            log.warn("verifySession记录IP聚集数据失败，不影响主流程. uid={}", uid, e);
        }
    }

    /**
     * 获取设备名称
     *
     * @param deviceId cjjid
     * @return 设备名称
     */
    public String getDeviceName(String deviceId) {
        try {
            String deviceName = "";
            DeviceResp device = null;
            try {
                device = deviceInfoFeignClient.getDevice(deviceId);
            } catch (Exception e) {
                return deviceName;
            }

            if (Objects.nonNull(device)) {
                String brand = device.getBrand();
                String model = device.getModel();
                if (StringUtils.startsWithIgnoreCase(model, brand)) {
                    deviceName = model;
                } else {
                    deviceName = String.format("%s %s", StringUtils.defaultString(brand, ""),
                            StringUtils.defaultString(model, ""));
                }
            }
            deviceName = deviceName.trim();
            return deviceName;
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * 校验session并获取用户信息
     *
     * @param uid
     * @param sessionId
     */
    public UserVo getUserInfo(String uid, String sessionId) {

        verifySession(uid, sessionId);
        return getUserInfo(uid);

    }

    /**
     * 获取用户信息
     *
     * @param uid
     */
    public UserVo getUserInfo(String uid) {

        User user = userDao.findOneByUid(uid);

        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS, "uid:" + uid);
        }
        UserVo map = dozerMapper.map(user, UserVo.class);
        map.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(map.getStatus()));
        return map;

    }

    /**
     * 获取用户信息（用户为空，不抛出异常，直接返回空）
     * @param uid uid
     * @return 用户信息
     */
    public UserVo getUserInfoV2(String uid) {
        User user = userDao.findOneByUid(uid);
        if (user == null) {
            return null;
        }
        UserVo map = dozerMapper.map(user, UserVo.class);
        map.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(map.getStatus()));
        return map;
    }

    /**
     * 获取用户信息
     *
     * @param mobile
     */
    public UserVo getUserInfoByMobile(String mobile) {

        User user = getUserByMobile(mobile);

        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS,
                    "mobile:" + mobile);
        }
        UserVo map = dozerMapper.map(user, UserVo.class);
        map.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(map.getStatus()));
        return map;
    }

    public User getUserByMobile(String mobile) {

        User user = userDao.findOneByMobileWithAllStatus(mobile);

        if (user == null) {
            return null;
        }

        if (user.getStatus() == null) {
            return user;
        }

        if (Objects.equals(configs.getUnionLogin(), 0)) {
            // 判断用户是否为联合登录渠道且状态为NO_PASSWORD，需要返回
            List<String> unionLoginChannels = configs.getUnionLoginChannels();
            if (unionLoginChannels.contains(user.getFromAppName()) && Meta.Status.NO_PASSWORD.equals(user.getStatus())) {
                return user;
            }
        } else {
            //加个开关，始终走这里。
            // 测试点
            if (Meta.Status.NO_PASSWORD.equals(user.getStatus()) || Meta.Status.NORMAL.equals(user.getStatus())) {
                return user;
            }
        }
        return null;
    }


    public void updateClosedUserMobile(String mobile, TraceBo traceBo) {
        if (regLockoutNewPolicySwitch(mobile)) {
            // 走注销后再次注册的新策略。
            log.info("{}:走注销后再次注册的新策略", mobile);
            updateClosedUserMobileV2(mobile, traceBo);
            return;
        }
        log.info("{}:走注销后再次注册的老策略", mobile);
        // 判断是否是第三次来注册
        User closedUser = userMapper.findOneByMobileWithAllStatus(String.format("%s_1", mobile));
        if (Objects.nonNull(closedUser)) {
            // 发送服务端埋点
            sendCreateUserFailTrackingMessage(mobile, traceBo != null ? traceBo.getBizBehaviorId() : null, ErrorCodes.ERR_COMMON_REGISTER_TIMES_LIMIT + "", ErrorMsgs.ERR_REGISTER_TIMES_LIMIT);
            throw new CjjClientException(ErrorCodes.ERR_COMMON_REGISTER_TIMES_LIMIT, ErrorMsgs.ERR_REGISTER_TIMES_LIMIT);
        }

        try {
            userDao.updateClosedUserMobile(mobile, mobile + "_1");
        } catch (DuplicateKeyException e) {
            // 发送服务端埋点
            sendCreateUserFailTrackingMessage(mobile, traceBo != null ? traceBo.getBizBehaviorId() : null, ErrorCodes.ERR_COMMON_REGISTER_TIMES_LIMIT + "", ErrorMsgs.ERR_REGISTER_TIMES_LIMIT);
            throw new CjjClientException(ErrorCodes.ERR_COMMON_REGISTER_TIMES_LIMIT, ErrorMsgs.ERR_REGISTER_TIMES_LIMIT, e.getMessage());
        }
    }

    /**
     * 判断是否走注册新策略
     *
     * @param mobile 手机号
     * @return 是否走注册新策略
     */
    public boolean regLockoutNewPolicySwitch(String mobile) {
        RuleContext context = RuleDataThreadLocal.getContext();
        if (context == null) {
            RuleDataThreadLocal.setContext(new HashMap<>());
            context = RuleDataThreadLocal.getContext();
        }

        try {
            context.put("mobile", mobile);
            return Objects.equals(switchConfig.getRegLockoutNewPolicySwitch(), 1);
        } finally {
            context.remove("mobile");
        }
    }


    /**
     * 注销后再次注册的限制逻辑和处理逻辑
     *
     * @param mobile  手机号
     * @param traceBo traceBo
     */
    public void updateClosedUserMobileV2(String mobile, TraceBo traceBo) {
        if (configs.getReRegisterWhiteList().contains(mobile)) {
            log.info("手机号命中白名单，不受注销次数限制：{}", mobile);
            return;
        }

        // 查询出当前手机号所有的注销记录。
        List<User> closedUsers = userDao.findByStatusAndMobileLike(Meta.Status.CLOSED.name(), mobile);
        if (closedUsers.isEmpty()) {
            return;
        }

        // 最后一次注销的记录
        closedUsers.sort((o1, o2) -> o2.getUpdatedAt().compareTo(o1.getUpdatedAt()));
        User lastUser = closedUsers.get(0);

        // 计算最后注销时间距离今天有多少天(自然天数)。
        int diffDay = DateUtil.dayDiff(lastUser.getUpdatedAt(), new Date());

        // 获取注销后，再次注销的策略
        Map<String, Integer> regLockoutPolicy = configs.getRegLockoutPolicy();
        Integer i = regLockoutPolicy.getOrDefault(String.valueOf(closedUsers.size()), regLockoutPolicy.getOrDefault("other", 90));
        // 如果间隔时间比配置的小，则拦截注册。
        if (diffDay <= i) {
            log.info("最后一次注销时间：{}，距离当天：{}，小于配置值：{}", lastUser.getUpdatedAt(), diffDay, i);
            // 发送服务端埋点
            sendCreateUserFailTrackingMessage(mobile, traceBo != null ? traceBo.getBizBehaviorId() : null, ErrorCodes.ERR_COMMON_REGISTER_TIMES_LIMIT + "", ErrorMsgs.ERR_REGISTER_TIMES_LIMIT);
            throw new CjjClientException(ErrorCodes.ERR_COMMON_REGISTER_TIMES_LIMIT, ErrorMsgs.ERR_REGISTER_TIMES_LIMIT);
        }
    }


    /**
     * 获取用户信息，包括已销户的
     *
     * @param mobile
     */
    public UserVo getUserInfoByMobileWithAllStatus(String mobile) {

        User user = userDao.findOneByMobileWithAllStatus(mobile);

        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS,
                    "mobile:" + mobile);
        }
        UserVo map = dozerMapper.map(user, UserVo.class);
        map.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(map.getStatus()));
        return map;

    }

    private int sum(String s) {
        int sum = 0;
        if (s != null) {
            for (int i = 0; i < s.length(); i++) {
                int factor = i + 1;
                sum += s.charAt(i) * factor * factor * factor;
            }
        }
        return sum;
    }

    /**
     * 在 userVo 中设置还呗 uid 和 sessionId
     *
     * @param userVo
     * @param mobile
     * @param deviceInfo
     * @param loginType
     */
    private void doLoginMore(UserVo userVo, String mobile, DeviceInfo deviceInfo, String loginType) {
        if (deviceInfo == null) {
            deviceInfo = new DeviceInfo();
        }

        if (StringUtils.isBlank(deviceInfo.getCjjId())) {
            deviceInfo.setCjjId(ParameterThreadLocal.getCjjId());
        }

        if (StringUtils.isBlank(deviceInfo.getClientIp())) {
            deviceInfo.setClientIp(ParameterThreadLocal.getRemoteAddr());
        }

        // 统一用户后，还呗uid和sessionId和拿铁的一致
        userVo.setHbSessionId(userVo.getSessionId());
        userVo.setHbUid(userVo.getUid());

        // 收集设备信息
        try {
            taskExecutor
                    .execute(new DoLoginMoreTask(userVo, mobile, deviceInfo, ParameterThreadLocal.getRequestChannel(), loginType));
        } catch (Exception e) {
            logger.error("Failed to create setHbSessionTask.", e);
        }
    }

    /**
     * 同步在还呗中创建用户 注：统一用户后，该接口只是在还呗内部保存设备信息
     *
     * @param uid
     * @param mobile
     * @param deviceInfo
     */
    private void createUserInHb(String uid, String mobile, DeviceInfo deviceInfo) {
        if (deviceInfo == null) {
            deviceInfo = new DeviceInfo();
        }

        if (StringUtils.isBlank(deviceInfo.getCjjId())) {
            deviceInfo.setCjjId(ParameterThreadLocal.getCjjId());
        }

        // 收集设备信息
        try {
            taskExecutor.execute(new CreateUserInHbTask(ParameterThreadLocal.getRequestChannel(), uid, mobile, deviceInfo));
        } catch (Exception e) {
            logger.error("Failed to create createUserInHbTask.", e);
        }
    }

    public void lockUserRegister(LockUserReq lockUserReq) {
        UserLockRegister userLockRegister = new UserLockRegister();
        userLockRegister.setUid(lockUserReq.getUid());
        userLockRegister.setMobile(lockUserReq.getMobile());
        userLockRegister.setLockStatus(true);
        userLockRegisterMapper.insertSelective(userLockRegister);
    }

    public void unlockUserRegister(LockUserReq lockUserReq) {
        UserLockRegisterExample example = new UserLockRegisterExample();
        example.createCriteria().andUidEqualTo(lockUserReq.getUid()).andMobileEqualTo(lockUserReq.getMobile())
                .andLockStatusEqualTo(true);
        UserLockRegister userLockRegister = new UserLockRegister();
        userLockRegister.setLockStatus(false);
        userLockRegisterMapper.updateByExampleSelective(userLockRegister, example);
    }

    public boolean isUserLockRegister(String mobile) {
        UserLockRegisterExample example = new UserLockRegisterExample();
        example.createCriteria().andMobileEqualTo(mobile).andLockStatusEqualTo(true);
        return userLockRegisterMapper.countByExample(example) > 0;
    }

    public String verifyDeviceByUid(String uid, String cjjId) {
        try {
            getUserInfo(uid);
        } catch (Exception e) {
            return "D#999";
        }

        List<String> uidWhiteList = configs.getUidWhiteListForDeviceVerify();
        if (uidWhiteList != null && uidWhiteList.contains(uid)) {
            return "TRUE";
        }

        List<UserAuthorizedDevice> authorizedDevices = getUserAuthorizedDevices(uid);

        boolean isValidDevice = false;

        for (UserAuthorizedDevice device : authorizedDevices) {
            if (cjjId.equals(device.getCjjId())) {
                isValidDevice = true;
                break;
            }
        }

        if (!isValidDevice) {
        	/* 在白名单中的手机号不验证设备。原因 "由于华为应用市场的工作人员需要使用还呗提供的账号， 登录还呗App进行体验，
        	但更换设备登录还呗需要进行验证码验证，故申请针对以上两个账户，解除更换设备登录需要验证码的设置，烦请协助处理，感谢。"
        	 */

            List<String> deviceCheckWhitelist = configs.getDeviceCheckWhitelist();
            if (deviceCheckWhitelist != null && deviceCheckWhitelist.size() > 0) {
                User user = userDao.findOneByUid(uid);
                if (user != null) {
                    for (String o : deviceCheckWhitelist) {
                        if (o.equals(user.getMobile())) {
                            isValidDevice = true;
                            break;
                        }
                    }
                }
            }
        }

        return isValidDevice ? "TRUE" : "FALSE";
    }

    public UserVo loginByMobile(String mobile, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {
        User user = userDao.findOneByMobileWithAllStatus(mobile);

        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT, ErrorMsgs.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT,
                    "mobile:" + mobile);
        }

        UserVo userVo = processLogin(user, deviceInfo, false, traceBo);
        syncUserApplyInfoEmail(userVo);
        return userVo;
    }

    public UserVo loginByUid(String uid, DeviceInfo deviceInfo, String loginType, TraceBo traceBo) throws GeneralSecurityException {
        User user = userDao.findOneByUid(uid);
        if (Objects.equals(configs.getAvatarUserConfig().getRollBack(), 1)) {
            //头像迁移有问题需要回滚。
            List<UserTemp1> userTemp1s = userTemp1Mapper.selectByUid(user.getUid());
            if (!userTemp1s.isEmpty()) {
                user.setAvatar(userTemp1s.get(0).getAvatar());
            }
        }
        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT, ErrorMsgs.ERR_USER_NOT_EXISTS_OR_PASSWORD_INCORRECT,
                    "uid:" + uid);
        }

        UserVo userVo = processLogin(user, deviceInfo, false, loginType, traceBo);
        syncUserApplyInfoEmail(userVo);
        return userVo;
    }

    private void syncUserApplyInfoEmail(UserVo userVo) {
        try {
            if (Objects.nonNull(userVo) && StringUtils.isBlank(userVo.getEmail())) {
                List<UserApplyInfoResp> userApplyInfos = customerDelegator.getUserApplyInfo(UserApplyInfoReq.builder().uid(userVo.getUid()).build());

                if (!CollectionUtils.isEmpty(userApplyInfos)) {
                    UserApplyInfoResp userApplyInfoResp = userApplyInfos.get(0);
                    String email = userApplyInfoResp.getEmail();
                    if (StringUtils.isNotBlank(email)) {
                        userVo.setEmail(email);
                        // 更新user表的邮箱
                        User updateUser = new User();
                        updateUser.setEmail(email);
                        updateUser.setUid(userVo.getUid());
                        userDao.updateUserExtendInfo(updateUser);
                    }
                }
            }
        } catch (Exception e) {
            log.error("user login syncUserApplyInfoEmail fail : {}", e.getMessage());
        }
    }

    /**
     * 是否是虚拟手机号
     *
     * @param mobile
     * @return
     */
    public boolean isVirtualMobile(String mobile) {
        return eTunnelDelegator.isVirtualMobile(mobile);
    }

    /**
     * 是否是虚拟手机号
     *
     * @param mobile
     * @return
     */
    public boolean isVirtualMobileWithException(String mobile) {
        boolean virtualMobile = isVirtualMobile(mobile);
        if (virtualMobile) {
            log.info("手机号为虚拟号：{}", mobile);
            throw new CjjClientException(ErrorCodes.VIRTUAL_MOBILE_ERR_CODE, ErrorMsgs.VIRTUAL_MOBILE_ERR_MSG);
        }
        return true;
    }

    /**
     * 手机号检查
     *
     * @param mobile
     */
    public void mobileCheck(String mobile) {
        // 手机号基础正则检查
        if (!PhoneNumUtils.validateMobile(mobile, configs.getMobileRegex())) {
            throw new CjjClientException(ErrorCodes.ERR_NOT_A_MOBILE_NUM, ErrorMsgs.ERR_NOT_A_MOBILE_NUM,
                    ErrorMsgs.ERR_NOT_A_MOBILE_NUM);
        }
        // 虚拟号检查
        isVirtualMobileWithException(mobile);
    }

    /**
     * 更新session的更新时间为当前时间，延长session过期时间
     *
     * @param uid
     * @param appName
     * @param sessionId
     */
    public void refreshSessionUpdateTime(String uid, String appName, String sessionId) {

        if (longSessionClose(uid, appName)) {
            if (Objects.equals(configs.getRefreshSessionUpdateTimeSwitch(), 1)) {
                // 验证session
                Session sessionInDb = sessionMapper.findSessionByUidAndAppName(uid, appName);
                if (sessionInDb == null || !sessionInDb.getSessionId().equalsIgnoreCase(sessionId)
                        || new Date().after(DateUtils.addMinutes(sessionInDb.getUpdatedAt(), configs.getSessionTimeout()))) {
                    log.warn("用户session [{}] 已过期，无法refreshSessionUpdateTime ，uid={}, appName={}", sessionId, uid, appName);
                    return;
                }
                int i = sessionMapper.refreshSessionUpdateTime(uid, appName);
                // 续期短session的时候，长session也一并续期
                longSessionMapper.updateUpdatedAtByUidAndAppName(uid, appName);
                log.info("user refreshSessionUpdateTime : {} , uid={}, appName={}", (i > 0), uid, appName);
            }
        } else {
            LongSession longSession = longSessionMapper.selectByUidAndAppName(uid, appName);
            if (longSession == null) {
                log.warn("长session不存在！不刷新：{}，{}", uid, appName);
                return;
            }
            //判断短session是否过期。
            Session shortSession = sessionMapper.findSessionByUidAndAppName(uid, appName);
            if (shortSession == null || !shortSession.getSessionId().equalsIgnoreCase(sessionId)
                    || new Date().after(DateUtils.addMinutes(shortSession.getUpdatedAt(), configs.getShortSessionTimeout()))) {
                log.warn("用户session [{}] 已过期，无法refreshSessionUpdateTime ，uid={}, appName={}", sessionId, uid, appName);
                return;
            }

            //判断长session是否过期
            if (new Date().after(DateUtils.addMinutes(longSession.getUpdatedAt(), configs.getLongSessionTimeout()))) {
                log.warn("用户的长session已过期，无法refreshSessionUpdateTime ，uid={}, appName={}", uid, appName);
                return;
            }

            int i = longSessionMapper.updateUpdatedAtByUidAndAppName(uid, appName);
            log.info("user refreshLongSessionUpdateTime : {} , uid={}, appName={}", (i > 0), uid, appName);
        }

    }


    private void checkParam(RefreshSessionReq refreshSessionReq) {
        if (StringUtils.isBlank(refreshSessionReq.getLongSessionId())) {
            log.info("longSessionId 不能为空！");
            throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
        }
        if (StringUtils.isBlank(refreshSessionReq.getUid())) {
            if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
                log.info("uid 不能为空！");
                throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
            }
            refreshSessionReq.setUid(ParameterThreadLocal.getUid());
        } else {
            ParameterThreadLocal.setUid(refreshSessionReq.getUid());
        }
        if (StringUtils.isBlank(refreshSessionReq.getAppName())) {
            if (StringUtils.isBlank(ParameterThreadLocal.getRequestChannel())) {
                log.info("appName 不能为空！");
                throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);
            }
            refreshSessionReq.setAppName(ParameterThreadLocal.getRequestChannel());
        } else {
            ParameterThreadLocal.setRequestChannel(refreshSessionReq.getAppName());
        }
    }

    /**
     * 根据长session，刷新长短session。
     *
     * @param refreshSessionReq
     * @return
     */
    public SessionResp refreshShortAndLongSessionByLongSession(RefreshSessionReq refreshSessionReq) {
        checkParam(refreshSessionReq);
        // 注销用户校验
        closedUserService.validate(refreshSessionReq.getUid());

        String key = String.format("refreshShortAndLongSessionByLongSession:%s", refreshSessionReq.getUid() + refreshSessionReq.getAppName());
        try {
            distributedLock.lock(key);
            //获取到长session。
            LongSession longSession = longSessionMapper.selectByUidAndAppName(refreshSessionReq.getUid(), refreshSessionReq.getAppName());
            if (longSession != null) {
                log.warn("长换长短查询出来的longSession：{} ：{}", longSession.getSessionId(), cn.hutool.core.date.DateUtil.formatDate(longSession.getUpdatedAt()));
            }
            if (longSession != null && refreshSessionReq.getLongSessionId().equalsIgnoreCase(longSession.getSessionId())
                    && Objects.equals(longSession.getDeviceId(), ParameterThreadLocal.getCjjId())
                    && new Date().before(DateUtils.addMinutes(longSession.getUpdatedAt(), configs.getLongSessionTimeout()))) {
                //更新长短session,并返回。
                log.warn("更新短session并返回！");
                String shortSessionId = generateSessionId(refreshSessionReq.getUid());
                longSessionMapper.updateUpdatedAtByUidAndAppName(refreshSessionReq.getUid(), refreshSessionReq.getAppName());
                return SessionResp.builder().longSessionId(refreshSessionReq.getLongSessionId()).sessionId(shortSessionId).build();
            } else {

                if (longSession != null && !Objects.equals(longSession.getDeviceId(), ParameterThreadLocal.getCjjId())) {
                    VerifySessionMessageConfig sessionConfig = configs.getVerifySessionMessageConfig();
                    // 排除特殊场景的设备ID
                    if (sessionConfig.isEnabled()
                            && !sessionConfig.getDiffDeviceExcludeCjjIds().contains(ParameterThreadLocal.getCjjId())) {
                        // 您的账号于5月6日12时05分在iPhoneX上登录
                        String dateStr = DateUtil.convert2Str(longSession.getUpdatedAt(), sessionConfig.getDiffDeviceSessionDateFormat());
                        String deviceName = getDeviceName(longSession.getDeviceId());
                        String message = sessionConfig.getDiffDeviceSessionMessage()
                                .replace("{date}", dateStr)
                                .replace("{deviceName}", StringUtils.defaultIfBlank(deviceName, sessionConfig.getDefaultDeviceName()));
                        throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, message);
                    }
                }
                //返回失败。
                log.info("长session验证失败！");
                sessionExpireReasonService.longSessionExpire(refreshSessionReq.getUid(), refreshSessionReq.getAppName());
                throw new CjjClientException(GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_CODE, GlobalErrorResponseConstants.SESSION_TIMEOUT_ERROR_MESSAGE);

            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    public class CreateUserInHbTask implements Runnable {

        private String appName;

        private String uid;

        private String mobile;

        private DeviceInfo deviceInfo;

        public CreateUserInHbTask(String appName, String uid, String mobile, DeviceInfo deviceInfo) {
            this.appName = appName;
            this.uid = uid;
            this.mobile = mobile;
            this.deviceInfo = deviceInfo;
        }

        @Override
        public void run() {
            try {
                DataSourceUtil.setDataSourceByUserId(uid);
                //等userloan下线以后走消息
                if (configs.getUserloanDependency().equals(1)) {
                    userLoanDelegator.createLatteUser(uid, mobile, deviceInfo);
                }
                //这里有个很奇怪的问题，明明是单独开线程调用接口时却带了r_c，因此r_c也需要在消息里体现
                userEventsProducer.createLatteUser(appName, uid, mobile, deviceInfo);
            } catch (Exception e) {
                DataSourceUtil.clearDataSourceType();
                logger.warn("Failed to create user in user loan. mobile=" + mobile, e);
            }
        }
    }

    public class DoLoginMoreTask implements Runnable {

        private UserVo userVo;

        private String mobile;

        private DeviceInfo deviceInfo;

        private String appName;

        private String loginType;

        public DoLoginMoreTask(UserVo userVo, String mobile, DeviceInfo deviceInfo, String appName, String loginType) {
            this.userVo = userVo;
            this.mobile = mobile;
            this.deviceInfo = deviceInfo;
            this.appName = appName;
            this.loginType = loginType;
        }

        @Override
        public void run() {
            try {
                DataSourceUtil.setDataSourceByAppName(appName, true);
                DataSourceUtil.setDataSourceByUserId(userVo.getUid());

                ParameterThreadLocal.setRequestChannel(appName);
                if (StringUtils.isNotBlank(deviceInfo.getCjjId())) {
                    userDao.saveFirstCjjIdIfNotYet(userVo.getUid(), deviceInfo.getCjjId());
                }
                Date currentDate = Utils.getCurrentDate();

                // 设置首登时间
                try {
                    // 根据用户登录记录设置首次登录时间，如已登录过取最早登录
                    User user = userMapper.findOneByUid(userVo.getUid());
                    if (user != null && user.getFirstLoginAt() == null) {
                        UserLoginRecord loginRecord = userLoginRecordMapper.getFirstLoginByUid(userVo.getUid());
                        // 未登录过
                        if (loginRecord == null) {
                            final Date firstLoginAt = userVo.getFirstLoginAt() == null ? currentDate : userVo.getFirstLoginAt();
                            userDao.saveFirstLoginAtIfNotYet(userVo.getUid(), firstLoginAt);
                        }
                        // 非首次登录
                        if (loginRecord != null) {
                            userDao.saveFirstLoginAtIfNotYet(userVo.getUid(), loginRecord.getCreatedAt());
                        }
                    }
                } catch (Exception e) {
                    log.error("用户首登时间设置失败", e);
                }

                // 统一用户后，该接口只是在还呗内部保存设备信息
                //等userloan下线以后走消息
                if (configs.getUserloanDependency().equals(1)) {
                    try {
                        userLoanDelegator.latteLogin(userVo.getUid(), mobile, deviceInfo);
                    } catch (Exception e) {
                        log.error("异常", e);
                    }
                }
                userEventsProducer.latteLogin(appName, userVo.getUid(), mobile, deviceInfo);
                //查询登录记录,若没有,发布首次登录事件（by产品线的）
                UserLoginRecord fuzzyFirstLoginRecord = userLoginRecordMapper
                        .getFuzzyFirstLoginRecord(userVo.getUid(), ParameterThreadLocal.getRequestChannelBase() + "%");
                // 清理信息，保留第一条登录记录
                UserLoginRecord firstLoginRecord = userLoginRecordMapper
                        .getFirstLoginRecord(userVo.getUid(), ParameterThreadLocal.getRequestChannelBase());

                //插入首登表逻辑改造。
                if (switchConfig.getFirstLoginSwitch().equals(0)) {
                    // 无用的代码
                    /**
                     * 查询app首登记录，上述的登录记录是根据产品线区分是否首登，而app的首登会出现误判，如通过h5登录过hb以后再通过app不会被认为是首登
                     * 因此新增判断app首登的逻辑，数据库里存在app_name相同或者存在app_name是"r_c_base+_" 如hb_1的情况认为不是首登，但是数据库仅存在hbapply数据时认为首登。
                     */
                    Integer flag = userLoginRecordMapper.checkFirstAppLoginRecord(userVo.getUid(), ParameterThreadLocal.getRequestChannelBase(), ParameterThreadLocal.getRequestChannelBase() + "\\_%");

                    //后续发现有bug，用户首次登陆hbapplyx（h5）会被认为首登，实际只需要app的首登，暂时没有区分app和h5的明确标准，此处过渡先直接硬编码比较r_c!=hbapplyx
                    if (flag == null && !"hbapplyx".equalsIgnoreCase(ParameterThreadLocal.getRequestChannelBase())) {
                        UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord(userVo.getUid(), deviceInfo.getCjjId(),
                                ParameterThreadLocal.getRequestChannelBase(), StringUtils.isEmpty(deviceInfo.getInnerAppVersion()) ? null : Integer.valueOf(deviceInfo.getInnerAppVersion()),
                                deviceInfo.getOsName(), deviceInfo.getProvince(), deviceInfo.getCity(),
                                deviceInfo.getChannel(), deviceInfo.getBrand(), currentDate
                        );
                        // TODO 查询userauth系统，用户登录的方式
                        userFirstLoginRecord.setLoginType(loginType);
                        userFirstLoginRecordMapper.save(userFirstLoginRecord);
                    }
                } else {
                    // 生产始终走这里
                    try {
                        // （为了减少特征平台的复杂度。）API渠道，尝试往首登表里面插入一条记录。
                        UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord();
                        userFirstLoginRecord.setUid(userVo.getUid());
                        userFirstLoginRecord.setFirstCjjId(deviceInfo.getCjjId());
                        userFirstLoginRecord.setAppName(ParameterThreadLocal.getRequestChannel());
                        userFirstLoginRecord.setInnerAppVersion(StringUtils.isEmpty(deviceInfo.getInnerAppVersion()) ? null : Integer.valueOf(deviceInfo.getInnerAppVersion()));
                        userFirstLoginRecord.setOsName(deviceInfo.getOsName());
                        userFirstLoginRecord.setProvince(deviceInfo.getProvince());
                        userFirstLoginRecord.setCity(deviceInfo.getCity());
                        userFirstLoginRecord.setChannel(deviceInfo.getChannel());
                        userFirstLoginRecord.setBrand(deviceInfo.getBrand());
                        userFirstLoginRecord.setLoginType(loginType);
                        firstLoginService.saveFirstLoginRecord(userFirstLoginRecord);
                    } catch (Exception e) {
                        log.error("插入首登表失败", e);
                    }
                }

                // 记录登录记录
                recordLogin();
                // 发送首登信息，在登录记录保存完之后发送，确保事件接受方可以查询到登录记录
                if (fuzzyFirstLoginRecord == null && !"ELMAPI".equals(appName)) {
                    String oaid = appService.getOaidByCjjIdAndAppName(deviceInfo.getCjjId(), appName);
                    userEventsProducer.sendFistLoginOnApp(userVo.getUid(), ParameterThreadLocal.getRequestChannelBase()
                            , mobile, currentDate.getTime(), deviceInfo, oaid);
                }

                if (firstLoginRecord != null && Objects.equals(switchConfig.getClearUserLoginRecord(), 1)) {
                    // 不再清理。都保留
                    try {
                        // 删除两天前的登录记录（保留首登）
                        Date minTime = new Date(System.currentTimeMillis() - 172800000l);
                        final int deleteNum = 100;
                        int loopNum = 0;

                        while (loopNum < 3) {
                            int count = userLoginRecordMapper.cleanUserLoginRecord(userVo.getUid()
                                    , ParameterThreadLocal.getRequestChannelBase(), firstLoginRecord.getId().longValue()
                                    , minTime, deleteNum);
                            if (count < deleteNum) {
                                break;
                            }
                            loopNum++;
                        }
                    } catch (Exception e) {
                        logger.warn("cleanUserLoginRecord error", e);
                    }
                }
            } catch (Exception e) {
                DataSourceUtil.clearDataSourceType();
                logger.warn("Failed in DoLoginMoreTask. mobile=" + mobile, e);
            } finally {
                //正常情况线程池中的线程不应该带r_c，设为null
                ParameterThreadLocal.setRequestChannel(null);
            }
        }

        private void recordLogin() {
            UserLoginRecord loginRecord = new UserLoginRecord();
            loginRecord.setCjjId(deviceInfo.getCjjId());
            loginRecord.setAppName(ParameterThreadLocal.getRequestChannelBase());
            loginRecord.setMobile(mobile);
            loginRecord.setUid(userVo.getUid());
            loginRecord.setSessionId(userVo.getSessionId());
            loginRecord.setIdfaUuid(deviceInfo.getIdfaUuid());
            loginRecord.setImei(deviceInfo.getImei());
            loginRecord.setOsName(deviceInfo.getOsName());
            loginRecord.setChannel(ParameterThreadLocal.getRequestChannel());

            loginRecord.setLongitude(deviceInfo.getLongitude());
            loginRecord.setLatitude(deviceInfo.getLatitude());
            loginRecord.setLbsCountry(deviceInfo.getCountry());
            loginRecord.setLbsProvince(deviceInfo.getProvince());
            loginRecord.setLbsCity(deviceInfo.getCity());
            loginRecord.setAndroidId(deviceInfo.getAndroidId());
            loginRecord.setBrandName(deviceInfo.getBrand());
            loginRecord.setBrandManufacturer(deviceInfo.getManufacturer());
            loginRecord.setDeviceModel(deviceInfo.getModel());
            loginRecord.setClientIp(deviceInfo.getClientIp());
            loginRecord.setSsid(deviceInfo.getSsid());
            loginRecord.setBssid(deviceInfo.getBssi());
//            loginRecord.setCreatedAt(new Date());
            userLoginRecordMapper.saveLoginRecord(loginRecord);

            try {
                ipAggregationService.recordUserLoginAsync(loginRecord.getUid(), loginRecord.getClientIp());
            } catch (Exception e) {
                log.warn("verifySession记录IP聚集数据失败，不影响主流程. uid={}", loginRecord.getUid(), e);
            }
            //特征迁移需求：http://wiki.caijj.net/pages/viewpage.action?pageId=321004641
            loginRecordConvertToEvent();

        }

        private void loginRecordConvertToEvent() {
            try {
                String loginRecordConvertToEvent = configs.getFeatureMigrationEventCodeMap().get("loginRecordConvertToEvent");
                if (StringUtils.isBlank(loginRecordConvertToEvent) || Objects.equals("0", loginRecordConvertToEvent)) {
                    log.info("登录发送事件关闭");
                    return;
                }
                if (StringUtils.isNotBlank(userVo.getUid())
                        && StringUtils.isNotBlank(ParameterThreadLocal.getRequestChannelBase())
                        && Arrays.asList("weapp", "weapp_zhxloan", "weapp_cash").contains(ParameterThreadLocal.getRequestChannelBase())
                ) {
                    log.debug("登录发送事件,过滤成功：{},{}", userVo.getUid(), ParameterThreadLocal.getRequestChannelBase());
                    UserLoginRecord userLoginRecord = userLoginRecordMapper.selectOneByUidAndWeappAndLast3(userVo.getUid());
                    if (userLoginRecord != null) {
                        JSONObject messageBody = new JSONObject();
                        messageBody.put("uid", userVo.getUid());
                        messageBody.put("createdAt", DateUtil.convert2Str(userLoginRecord.getCreatedAt(), DateUtil.NYRSFM_1));
                        log.info("登录发送事件：{}", messageBody);
                        eventProducer.send(
                                StringUtils.defaultString(configs.getFeatureMigrationEventCodeMap().get("rt_usr_first_login_time_mp"), "usr_lgn_1st_weapp_last3")
                                , System.currentTimeMillis()
                                , userVo.getUid(),
                                messageBody);
                    }
                } else {
                    log.debug("登录发送事件,过滤失败：{},{}", userVo.getUid(), ParameterThreadLocal.getRequestChannelBase());
                }
            } catch (Exception e) {
                log.info("登录发送事件失败", e);
            }

        }
    }


    /**
     * api注册（带锁，并发安全）
     *
     * @param mobile 手机号
     * @return UserVo
     * @throws GeneralSecurityException GeneralSecurityException
     */
    public UserVo openLoginWithLock(String mobile) throws GeneralSecurityException {
        boolean lock = false;
        try {
            lock = distributedLock.tryLock(String.format(userSaveLock, mobile));
            if (!lock) {
                throw new CjjServerException(422,
                        "访问太频繁了，请稍后再试！");
            }

            return openLogin(mobile);

        } finally {
            if (lock) {
                distributedLock.unlock(String.format(userSaveLock, mobile));
            }
        }
    }

    // api渠道调用
    public UserVo openLogin(String mobile) throws GeneralSecurityException {
        User user = userDao.findOneByMobileWithAllStatus(mobile);
        TraceBo traceBo = new TraceBo();
        traceBo.setBizBehaviorId(UUID.randomUUID().toString());

        if (Objects.equals(switchConfig.getOpenLoginCheckStats(), 1) && user != null) {
            if (Meta.Status.CLOSED.equals(user.getStatus())) {
                updateClosedUserMobile(mobile, traceBo);

                User finalUser = user;
                DoubleWriterUtils.doubleWriterNoReturn(
                        "UserService.openLogin"
                        , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                        , () -> weixinUserLoginService.unbind(finalUser.getUid())
                        , () -> weixinUserLoginThirdPartyService.unbind(finalUser.getUid())
                );

                user = null;
            }
        }

        String uid = null;
        if (user == null) {
            uid = generateUid(mobile, traceBo);
            user = new User(uid, mobile);
            user.setNickname(configs.getDefaultNicknamePrefix() + sum(uid));
            user.setFromAppName(ParameterThreadLocal.getRequestChannel());
            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                user.setStatus(Meta.Status.NORMAL);
            } else {
                user.setStatus(Meta.Status.NO_PASSWORD);
            }
            userDao.save(user);
            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                userRegistryDao.updateStatusByUid(Meta.Status.NORMAL.name(), uid);
            }
            // 发布注册事件
            publishRegisterEvent(mobile, uid, traceBo.getBizBehaviorId(),null);
            // 服务端埋点（用户登录注册创建账号）
            sendCreateUserTrackingMessage(user.getMobile(), user.getUid(), user.getCreatedAt(), traceBo.getBizBehaviorId());
            // 数据库迁移阿里云，原user上的触发器删除（insert into user_mobile_hash(mobile_md5, uid, mobile) values (md5(new.mobile), new.uid, new.mobile) on duplicate key update uid = new.uid），改用java实现
            if (Objects.equals(configs.getMobileHashAddIdRollback(), 0)) {
                userMobileHashMapper.saveOrUpdate(user.getMobile(), user.getUid());
            }
            userEventsProducer.signUpWithApi(uid, mobile);
        } else {
            uid = user.getUid();
        }

        UserVo userVo = new UserVo();
        userVo.setUid(uid);
        userVo.setMobile(mobile);
        userVo.setUserToken(generateUserToken(uid));
        userVo.setSessionId(generateSessionId(uid));
        userVo.setLongSessionId(generateLongSessionId(uid, null)); // api渠道，不应该生成会话，所以不报服务端埋点

        try {
            if (switchConfig.getFirstLoginSwitch().equals(1)) {
                // （为了减少特征平台的复杂度。）API渠道，尝试往首登表里面插入一条记录。
                UserFirstLoginRecord userFirstLoginRecord = new UserFirstLoginRecord();
                userFirstLoginRecord.setUid(uid);
                userFirstLoginRecord.setFirstCjjId(ParameterThreadLocal.getCjjId());
                userFirstLoginRecord.setAppName(ParameterThreadLocal.getRequestChannel());
                userFirstLoginRecord.setInnerAppVersion(ParameterThreadLocal.getIv());
                userFirstLoginRecord.setOsName(ParameterThreadLocal.getOs());
                userFirstLoginRecord.setLoginType("API");
                firstLoginService.saveFirstLoginRecord(userFirstLoginRecord);
            }
        } catch (Exception e) {
            log.error("插入首登表失败", e);
        }
        return userVo;
    }

    /**
     * 注册接口（线程安全）
     *
     * @param mobile     手机号
     * @param deviceInfo 设备信息
     * @param traceBo    埋点相关
     * @return user信息
     * @throws GeneralSecurityException 异常
     */
    public UserVo registerWithLock(String mobile, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {
        boolean lock = false;
        try {
            lock = distributedLock.tryLock(String.format(userSaveLock, mobile));
            if (!lock) {
                throw new CjjServerException(422,
                        "访问太频繁了，请稍后再试！");
            }
            return register(mobile, deviceInfo, traceBo);

        } finally {
            if (lock) {
                distributedLock.unlock(String.format(userSaveLock, mobile));
            }
        }
    }


    /**
     * 联合登录注册
     */
    public UserVo register(String mobile, DeviceInfo deviceInfo, TraceBo traceBo) throws GeneralSecurityException {
        User user = userDao.findOneByMobileWithAllStatus(mobile);

        if (user != null && Meta.Status.CLOSED.equals(user.getStatus())
                && configs.getUserCancelReRegisterSwitch() == UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON) {
            updateClosedUserMobile(mobile, traceBo);

            User finalUser = user;
            DoubleWriterUtils.doubleWriterNoReturn(
                    "UserService.register"
                    , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                    , () -> weixinUserLoginService.unbind(finalUser.getUid())
                    , () -> weixinUserLoginThirdPartyService.unbind(finalUser.getUid())
            );

            user = null;
        }

        String uid;
        Meta.Status status;
        if (user == null) {
            uid = generateUid(mobile, traceBo);
            user = new User(uid, mobile);
            user.setNickname(configs.getDefaultNicknamePrefix() + sum(uid));
            user.setFromAppName(ParameterThreadLocal.getRequestChannel());

            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                user.setStatus(Meta.Status.NORMAL);
                status = Meta.Status.NORMAL;
            } else {
                user.setStatus(Meta.Status.NO_PASSWORD);
                status = Meta.Status.NO_PASSWORD;
            }
            userDao.save(user);
            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                userRegistryDao.updateStatusByUid(Meta.Status.NORMAL.name(), uid);
            }
            // 发布注册事件
            publishRegisterEvent(mobile, uid, traceBo == null ? null : traceBo.getBizBehaviorId(), traceBo == null ? null : traceBo.getChannel());
            // 服务端埋点（用户登录注册创建账号）
            sendCreateUserTrackingMessage(user.getMobile(), user.getUid(), user.getCreatedAt(), traceBo == null ? null : traceBo.getBizBehaviorId());
            if (Objects.equals(configs.getMobileHashAddIdRollback(), 0)) {
                userMobileHashMapper.saveOrUpdate(user.getMobile(), user.getUid());
            }
            if (deviceInfo != null) {
                userEventsProducer.sendSignUp(uid, mobile, "", deviceInfo.getCjjId(), deviceInfo.getTdid(),
                        StringUtils.isNotBlank(deviceInfo.getIdfaUuid()) ? deviceInfo.getIdfaUuid() : deviceInfo.getImei(), "");
            } else {
                userEventsProducer.sendSignUp(uid, mobile, null);
            }
        } else {
            uid = user.getUid();
            status = user.getStatus();
        }

        UserVo userVo = new UserVo();
        userVo.setUid(uid);
        userVo.setMobile(mobile);
        userVo.setUserToken(generateUserToken(uid));
        userVo.setSessionId(generateSessionId(uid));
        userVo.setLongSessionId(generateLongSessionId(uid, traceBo));
        userVo.setStatus(status);
        userVo.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(status));
        return userVo;
    }

    private void publishRegisterEvent(String mobile, String uid, String bizBehaviorId,String channel) {
        RegisterEvent registerEvent = new RegisterEvent(this);
        registerEvent.setUid(uid);
        registerEvent.setMobile(mobile);
        registerEvent.setBizSerialNo(bizBehaviorId);
        registerEvent.setChannel(channel);
        eventPublisher.publishEvent(registerEvent);
    }

    public void cleanUserPendingMessage() {
        userPendingMessageMapper.cleanMessage();
    }

    public List<String> getUidsByMobiles(List<String> mobiles) {
        if (mobiles == null || mobiles.size() > 1000 /* 暂时硬限制一次查询不能超过1000个 */) {
            throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "mobiles 为空或者超过数量");
        }

        return userDao.findUidsByMobiles(mobiles);
    }

    /**
     * 根据手机号获取下一步动作
     *
     * @param bizType
     * @param mobile
     * @param otp
     * @return
     */
    public MobileNextResp mobileNext(Meta.MobileNextBizType bizType, String mobile, String otp) {
        if (isUserLockRegister(mobile)) {
            throw new CjjClientException(ErrorCodes.ERR_CHANGE_MOBILE_AUDITING_CODE, ErrorMsgs.ERR_CHANGE_MOBILE_AUDITING_MSG);
        }
        if (!PhoneNumUtils.validateMobile(mobile, configs.getMobileRegex())) {
            throw new CjjClientException(ErrorCodes.ERR_NOT_A_MOBILE_NUM, ErrorMsgs.ERR_NOT_A_MOBILE_NUM,
                    ErrorMsgs.ERR_NOT_A_MOBILE_NUM);
        }


        MobileNextResp resp = new MobileNextResp();
        if (Meta.MobileNextBizType.ACCESS.equals(bizType) &&
                (isNewVersion() || isJxd())
                && isNoPassword(mobile)) {
            MobileNextResp mobileNextResp = checkNewLoginUserAndProcess(mobile, bizType);
            if (mobileNextResp != null) {
                return mobileNextResp;
            }

            resp.setNext(MobileNext.VALIDATE);
            return resp;
        }

        if (StringUtils.isBlank(otp)) {
            boolean supportCaptcha = (("a".equals(ParameterThreadLocal.getOs()) && ParameterThreadLocal.getIv() >= 66)
                    || ("i".equals(ParameterThreadLocal.getOs()) && ParameterThreadLocal.getIv() >= 10300));
            final String action = "MOBILE_NEXT";
            if (supportCaptcha && !Meta.MobileNextBizType.FORGET_PWD.equals(bizType)) {
                String cjjId = ParameterThreadLocal.getCjjId();
                if (StringUtils.isBlank(cjjId)) {
                    log.info("兼容没有传cjjId,不计算极验次数：{}", ParameterThreadLocal.getRequestId());
                    resp.setNext(MobileNext.CAPTCHA);
                    return resp;
                }

                AppAction appAction = appActionMapper.select(cjjId, action); // 获取上次操作时间

                int captchaRetriesToday = 0;
                if (appAction != null && DateUtils.isSameDay(appAction.getLastActAt(), new Date())) {
                    captchaRetriesToday = appAction.getRetriesToday();
                    if (captchaRetriesToday >= configs.getCaptchaLimitsDaily()) {
                        throw new CjjClientException(ErrorCodes.ERR_CAPTCHA_LIMITS, ErrorMsgs.ERR_CAPTCHA_LIMITS);
                    }
                }

                if (appAction != null && new Date().before(DateUtils
                        .addSeconds(appAction.getLastActAt(), configs.getCaptchaWithinSecondsForMultiInput()))) {
                    captchaRetriesToday++;
                    resp.setNext(MobileNext.CAPTCHA);
                }

                appActionMapper
                        .saveOrUpdate(cjjId, action, mobile, captchaRetriesToday); // 更新当前操作

                if (MobileNext.CAPTCHA.equals(resp.getNext())) {
                    return resp;
                }
            }
        } else {
            VerifyOtpReq req = new VerifyOtpReq();
            req.setKey(mobile);
            req.setOtp(otp);
            req.setType("MOBILE_NEXT");
            securityserviceFeignDelegator.verify(req);
        }

        if (Meta.MobileNextBizType.ACCESS.equals(bizType)) {
            User user = userDao.findOneByMobileWithAllStatus(mobile);
            boolean shouldRegister = true;
            if (user != null) {
                if (Meta.Status.CLOSED.equals(user.getStatus())) {
                    if (configs.getUserCancelReRegisterSwitch() == UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_OFF) {
                        throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
                    }
                } else if (!Meta.Status.NO_PASSWORD.equals(user.getStatus())) {
                    // 接口无调用，无需兼容状态
                    // 账号已存在
                    shouldRegister = false;
                }
            }

            if (shouldRegister) {
                resp.setNext(MobileNext.REGISTER);
                VcodeResp vcodeResp = requestVcode(mobile, VcodeType.REGISTER.getName(), SmsType.SMS.name());
                resp.setVcodeLen(vcodeResp.getVcodeLen());
                resp.setSeqNo(vcodeResp.getSeqNo());
            } else {
                resp.setNext(MobileNext.LOGIN);
                //查询该APP上的登录记录,若没有,则表明是在别的APP上注册的用户
                UserLoginRecord latestLoginRecord = userLoginRecordMapper
                        .getLatestByUidAndAppName(user.getUid(), ParameterThreadLocal.getRequestChannelBase());
                if (latestLoginRecord == null) {
                    userEventsProducer.sendRegisteredUserSignUpAgain(user.getUid(), mobile, user.getCreatedAt());
                    resp.setTip(getErrorMobileInUse(user.getFromAppName()));
                }
            }

        } else if (Meta.MobileNextBizType.FORGET_PWD.equals(bizType)) {
            User user = userDao.findOne(mobile);
            if (user == null) {
                throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS,
                        "mobile:" + mobile);
            } else if (user.getStatus() != null && user.getStatus() == Meta.Status.CLOSED) {
                if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                    throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL, "mobile:" + mobile);
                } else {
                    throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED, "mobile:" + mobile);
                }
            }

            UserRealInfo userRealInfo = cardUserFeignClient.getUserInfoByUid(user.getUid());
            if (userRealInfo == null) {
                resp.setNext(MobileNext.RESET_PWD);
                VcodeResp vcodeResp = requestVcode(mobile, VcodeType.CHANGELOGINPWD.getName(), SmsType.SMS.name());
                resp.setVcodeLen(vcodeResp.getVcodeLen());
                resp.setSeqNo(vcodeResp.getSeqNo());
            } else {
                resp.setNext(MobileNext.ID_VERIFY);
                resp.setRealName(desense(userRealInfo.getUname()));
            }
        } else {
            // nothing to do for now
        }

        return resp;
    }

    @Deprecated
    private boolean isNoPassword(String mobile) {
        User user = userDao.findOneByMobileWithAllStatus(mobile);
        // 接口无调用量，NO_PASSWORD 无需处理
        return user != null && Meta.Status.NO_PASSWORD.equals(user.getStatus());
    }

    private boolean isNewVersion() {
        String osName = ParameterThreadLocal.getOs();
        Integer innerAppVersion = ParameterThreadLocal.getIv();
        return ("a".equals(osName) && innerAppVersion >= configs.getApiCallClientVersionConfigBo()
                .getAndroidVersion()) ||
                ("i".equals(osName) && innerAppVersion >= configs.getApiCallClientVersionConfigBo().getIosVersion());
    }

    private boolean isJxd() {
        return "web".equalsIgnoreCase(ParameterThreadLocal.getOs()) && StringUtils
                .isNotBlank(ParameterThreadLocal.getRequestChannel())
                && ParameterThreadLocal.getRequestChannel().toLowerCase().startsWith("jxd");
    }

    /**
     * 验证身份信息
     *
     * @param certificateNo
     * @param realName
     * @param mobile
     * @return
     */
    public VerifyIdResp verifyId(String certificateNo, String realName, String mobile) {
        User user = userDao.findOne(mobile);
        if (user == null) {
            throw new CjjClientException(ErrorCodes.ERR_VERIFY_REAL_INFO_FAILED, ErrorMsgs.ERR_VERIFY_REAL_INFO_FAILED
                    , "mobile = " + mobile);
        }
        if (StringUtils.isBlank(certificateNo) || StringUtils.isBlank(realName)) {
            throw new CjjClientException(ErrorCodes.ERR_VERIFY_REAL_INFO_FAILED, ErrorMsgs.ERR_VERIFY_REAL_INFO_FAILED
                    , "mobile = " + mobile);
        }
        certificateNo = certificateNo.replaceAll(" ", "");
        realName = realName.replaceAll(" ", "");


        UserRealInfo userRealInfo = cardUserFeignClient.getUserInfoByUid(user.getUid());
        boolean validated = false;
        if (userRealInfo != null) {
            if (StringUtils.equalsIgnoreCase(certificateNo, userRealInfo.getCertificateNo())
                    && StringUtils.equals(realName, desense(userRealInfo.getUname()))) {
                validated = true;
            }
        }

        if (validated) {
            VcodeResp vcodeResp = requestVcode(mobile, VcodeType.CHANGELOGINPWD.getName(), SmsType.SMS.name());
            return VerifyIdResp.builder().seqNo(vcodeResp.getSeqNo())
                    .vcodeLen(vcodeResp.getVcodeLen()).build();
        } else {
            throw new CjjClientException(ErrorCodes.ERR_VERIFY_REAL_INFO_FAILED, ErrorMsgs.ERR_VERIFY_REAL_INFO_FAILED
                    , "mobile = " + mobile);
        }
    }

    /**
     * 验证动码并返回用于下一步动作的token
     *
     * @param mobile
     * @param seqNo
     * @param vcode
     * @return
     */
    public OTPResp verifyVcode(String mobile, String seqNo, String vcode) {
        vcodeFeignClient.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(vcode).build());
        GenerateOtpReq req = new GenerateOtpReq();
        req.setType(OtpType.VCODE.name());
        req.setKey(mobile);
        req.setExpirySeconds(5 * 60);
        return OTPResp.builder().otp(securityserviceFeignDelegator.generate(req).getOtp()).build();
    }

    /**
     * 验证动码，并且若指定创建用户，则创建用户
     *
     * @param mobile       mobile
     * @param seqNo        seqNo
     * @param vcode        vcode
     * @param toCreateUser toCreateUser
     * @return SessionResp
     */
    public SessionResp internalVerifyVcodeWithLock(String mobile, String seqNo, String vcode, boolean toCreateUser) {
        boolean lock = false;
        try {
            lock = distributedLock.tryLock(String.format(userSaveLock, mobile));
            if (!lock) {
                throw new CjjServerException(422,
                        "访问太频繁了，请稍后再试！");
            }
            return internalVerifyVcode(mobile, seqNo, vcode, toCreateUser);
        } finally {
            if (lock) {
                distributedLock.unlock(String.format(userSaveLock, mobile));
            }
        }
    }


    /**
     * 验证动码，并且若指定创建用户，则创建用户
     *
     * @param mobile
     * @param seqNo
     * @param vcode
     * @return
     * @Param toCreateUser
     */
    // 无调用量
    public SessionResp internalVerifyVcode(String mobile, String seqNo, String vcode, boolean toCreateUser) {
        if (!configs.getMobileVerifyMock().equals(1)) {
            vcodeFeignClient.verifyVCode(VerifyVCodeReq.builder().mobile(mobile).seqNo(seqNo).vcode(vcode).build());
        }

        User user = userDao.findOneByMobileWithAllStatus(mobile);
        if (user == null) {
            if (toCreateUser) {
                String uid = generateUid(mobile, null);

                // 以手机号作为默认密码
                String pwd = null;
                pwd = DigestUtils.sha256Hex(mobile.getBytes(StandardCharsets.UTF_8));

                PlainLoginPasswordReq req = new PlainLoginPasswordReq();
                req.setPlainLoginPwd(pwd);
                req.setUid(uid);
                securityserviceFeignDelegator.setPlainLoginPassword(req);

                user = new User(uid, mobile);
                user.setNickname(configs.getDefaultNicknamePrefix() + sum(uid));
                user.setFromAppName(ParameterThreadLocal.getRequestChannel());
                // 测试点
                if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                    user.setStatus(Meta.Status.NORMAL);
                }
                userDao.save(user);
                // 测试点
                if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                    userRegistryDao.updateStatusByUid(Meta.Status.NORMAL.name(), uid);
                }

                // 发布注册事件
                publishRegisterEvent(mobile, uid, null,null);
                // 服务端埋点（用户登录注册创建账号）
                sendCreateUserTrackingMessage(user.getMobile(), user.getUid(), user.getCreatedAt(), null);
                // 数据库迁移阿里云，原user上的触发器删除（insert into user_mobile_hash(mobile_md5, uid, mobile) values (md5(new.mobile), new.uid, new.mobile) on duplicate key update uid = new.uid），改用java实现
                if (Objects.equals(configs.getMobileHashAddIdRollback(), 0)) {
                    userMobileHashMapper.saveOrUpdate(user.getMobile(), user.getUid());
                }
                // 记录来源渠道(若有)
                if (StringUtils.isNotBlank(ParameterThreadLocal.getTrackingCampaign())) {
                    UserChannel userChannel = new UserChannel(uid, mobile, ParameterThreadLocal.getRequestChannel(),
                            ParameterThreadLocal.getTrackingCampaign());
                    userChannelMapper.save(userChannel);
                }

                userEventsProducer.sendSignUp(uid, mobile, null);
            }
        } else if (Meta.Status.CLOSED.equals(user.getStatus())) {
            if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL);
            } else {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
            }
        }

        SessionResp sessionResp = new SessionResp();
        if (user != null) {
            sessionResp.setUid(user.getUid());
            sessionResp.setSessionId(generateSessionId(user.getUid()));
            sessionResp.setLongSessionId(generateLongSessionId(user.getUid(), null));// 无调用量
        }
        return sessionResp;
    }

    /**
     * 设置修改登录密码，需验证 one time password
     *
     * @param mobile
     * @param cipherLoginPwd
     * @param keyVersion
     * @param deviceInfo
     * @param tdId
     * @param otp
     * @param autoLogin
     * @return
     * @throws GeneralSecurityException
     */
    //无调用量
    public UserVo setLoginPwdWithOTP(String mobile, String cipherLoginPwd, String keyVersion, DeviceInfo deviceInfo, String tdId,
                                     String otp, Boolean autoLogin, String inviteCode, TraceBo traceBo) throws GeneralSecurityException {
        VerifyOtpReq req = new VerifyOtpReq();
        req.setKey(mobile);
        req.setOtp(otp);
        req.setType(OtpType.VCODE.name());
        try {
            securityserviceFeignDelegator.verify(req);
        } catch (Exception e) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "发呆时间太长，请返回并重新注册", e);
        }

        setLoginPwdWithLock(mobile, cipherLoginPwd, Integer
                .parseInt(keyVersion.split("_")[1]), null, deviceInfo, ParameterThreadLocal
                .getCjjId(), tdId, inviteCode, traceBo);

        if (autoLogin != null && autoLogin.booleanValue()) {
            User user = userDao.findOneByMobile(mobile);
            return processLogin(user, deviceInfo, true, traceBo);
        } else {
            return null;
        }
    }

    /**
     * 获取用户首次登陆信息
     *
     * @param uid
     * @param appNme
     * @return
     */
    public UserLoginRecordResp getFirstLoginRecord(String uid, String appNme) {
        UserLoginRecord loginRecord = userLoginRecordMapper.getFuzzyFirstLoginRecord(uid, appNme + "%");
        if (loginRecord == null) {
            return null;
        } else {
            String oaid = appService.getOaidByCjjIdAndAppName(loginRecord.getCjjId(), appNme);

            return UserLoginRecordResp.builder()
                    .uid(loginRecord.getUid()).mobile(loginRecord.getMobile()).cjjId(loginRecord.getCjjId())
                    .appName(loginRecord.getAppName()).osName(loginRecord.getOsName())
                    .loginAt(loginRecord.getCreatedAt())
                    .idfaUuid(loginRecord.getIdfaUuid())
                    .imei(loginRecord.getImei())
                    .oaid(oaid)
                    .androidId(getAndroidIdByDeviceInfo(uid, loginRecord.getCjjId()))
                    .build();
        }
    }

    /**
     * 根据uid和appName列表精确获取用户首次登陆的信息
     *
     * @param uid
     * @param appNameList
     * @return
     */
    public UserLoginRecordResp getExactFirstLoginRecord(String uid, List<String> appNameList) {
        UserLoginRecord loginRecord = userLoginRecordMapper.getExactFirstLoginRecord(uid, appNameList);
        if (loginRecord == null) {
            return null;
        } else {
            String oaid = appService.getOaidByCjjIdAndAppName(loginRecord.getCjjId(), loginRecord.getAppName());

            return UserLoginRecordResp.builder()
                    .uid(loginRecord.getUid())
                    .mobile(loginRecord.getMobile())
                    .cjjId(loginRecord.getCjjId())
                    .appName(loginRecord.getAppName())
                    .osName(loginRecord.getOsName())
                    .loginAt(loginRecord.getCreatedAt())
                    .idfaUuid(loginRecord.getIdfaUuid())
                    .imei(loginRecord.getImei())
                    .oaid(oaid)
                    .androidId(getAndroidIdByDeviceInfo(uid, loginRecord.getCjjId()))
                    .build();
        }
    }

    private String getAndroidIdByDeviceInfo(String uid, String cjjId) {
        try {
            List<DeviceBo> deviceList = deviceInfoFeignClient.getDeviceList(uid);
            if (!CollectionUtils.isEmpty(deviceList)) {
                return deviceList.stream().filter(deviceBo -> StringUtils.equals(cjjId, deviceBo.getCjjId())).map(DeviceBo::getAndroidId).findFirst().orElse(null);
            }
        } catch (Exception e) {
            log.warn("deviceInfo getDeviceList call error", e);
        }
        return null;
    }


    private String desense(String realName) {
        if (StringUtils.isBlank(realName)) {
            return realName;
        }

        int nameLen = realName.length();
        String[] masked = new String[nameLen];
        for (int i = 0; i < nameLen - 1; i++) {
            masked[i] = "*";
        }
        masked[nameLen - 1] = realName.charAt(nameLen - 1) + "";

        return StringUtils.join(masked);
    }

    public void cleanUserLoginRecordJob() {
        Date minTime = new Date(System.currentTimeMillis() - 172800000l);
        int start = 0;
        final int limitSize = 300;
        List<String> uids = userDao.selectUidsByPage(minTime, start, limitSize);

        while (!CollectionUtils.isEmpty(uids)) {
            for (String uid : uids) {
                cleanUserLoginRecord(uid, minTime);
            }

            start = start + limitSize;
            uids = userDao.selectUidsByPage(minTime, start, limitSize);
        }

        log.info("clean user login record success ..");

    }

    /**
     * 清理用户2天前登录记录（且保留第一次和最后一次登录记录）
     *
     * @param uid
     * @param minTime
     */
    public void cleanUserLoginRecord(String uid, Date minTime) {
        final int deleteNum = 300;
        try {
            //查询用户2天前各个app登录次数
            List<Map<String, Object>> resultList = userLoginRecordMapper.countByUidAndAppNameAndDate(uid, minTime);
            if (!CollectionUtils.isEmpty(resultList)) {
                for (Map<String, Object> map : resultList) {
                    if (map != null && map.containsKey("c")) {
                        String appName = map.get("appName") == null ? null : map.get("appName").toString();
                        int size = Integer.parseInt(map.get("c").toString()); // 2天前登录次数
                        //登录次数>2,删除中间登录记录
                        if (size > 2) {
                            Map<String, Long> idMap = userLoginRecordMapper.selectMinAndMaxId(uid, appName);
                            Long maxId = idMap.get("maxId");  //  最新一次登录记录ID
                            Long minId = idMap.get("minId");  //  第一次登录记录ID
                            while (true) {
                                int count = userLoginRecordMapper
                                        .deleteUserLoginRecord(uid, appName, minId, maxId, minTime, deleteNum);
                                if (count < deleteNum) {
                                    break;
                                }
                            }

                            try {
                                Thread.sleep(5000L);
                            } catch (InterruptedException e) {
                                //ignore
                            }
                        }
                    }
                }

            }


        } catch (Exception e) {
            logger.warn("cleanUserLoginRecordJob error", e);
        }

    }

    /**
     * 查询不同数据源下mobile对应的uids
     *
     * @param mobile
     * @return
     */
    public List<String> getUidsByMobileFromDiffDs(String mobile) {
        List<String> uids = new ArrayList<>();
        try {
            DataSourceUtil.setDataSourceType(DynamicDataSource.DataSourceContextHolder.KEY_HUANBEI);
            User user = getUserByMobile(mobile);
            if (user != null) {
                uids.add(user.getUid());
            }

            if (!Objects.equals(configs.getRemoveLanshanSwitch(), 1)) {
                DataSourceUtil.setDataSourceType(DynamicDataSource.DataSourceContextHolder.KEY_LANSHAN);
                User jxdUser = getUserByMobile(mobile);
                if (jxdUser != null) {
                    uids.add(jxdUser.getUid());
                }
            }

        } finally {
            DataSourceUtil.clearDataSourceType();
        }
        return uids;
    }

    /**
     * 联合登录-设置登录密码-修改状态
     *
     * @param uid
     */
    public void setUnionLoginPasswordByUid(String uid) {
        User current = userDao.findOneByUid(uid);
        if (null == current) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS);
        }

        if (Meta.Status.NO_PASSWORD.equals(current.getStatus())) {
            // 测试点
            if (userStatusSwitchService.writeNormalStateSwitch(uid)) {
                // 开关打开时，不再更新成null，因为已经写入了新状态normal
            } else {
                // 设置完登录密码后更新用户状态
                userDao.updateUserStatusNull(uid);
            }
        } else if (Meta.Status.CLOSED.equals(current.getStatus())) {
            if (UserConstants.USER_CANCEL_RE_REGISTER_SWITCH_ON == configs.getUserCancelReRegisterSwitch()) {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CANCEL, ErrorMsgs.ERR_ACCOUNT_CANCEL);
            } else {
                throw new CjjClientException(ErrorCodes.ERR_ACCOUNT_CLOSED, ErrorMsgs.ERR_ACCOUNT_CLOSED);
            }
        }
    }

    public String queryUidByMobile(String mobile) {
        try {
            UserVo userInfoByMobile = getUserInfoByMobile(mobile);
            return userInfoByMobile.getUid();
        } catch (CjjClientException e) {
            if (e.getCode() == ErrorCodes.ERR_USER_NOT_EXISTS) {
                return null;
            } else {
                log.warn("获取用户异常：{},{}", mobile, ParameterThreadLocal.getRequestId(), e);
                throw e;
            }
        }
    }

    /**
     * 是否有注销历史
     *
     * @param mobile 手机号
     */
    public boolean hasCancelHistory(String mobile) {
        List<User> allUserByMobile = userDao.findClosedUserByMobile(mobile);
        return !CollectionUtils.isEmpty(allUserByMobile);
    }

    /**
     * 获取用户注销历史
     *
     * @param mobile      mobile
     * @param currentUser currentUser
     * @return List<User>
     */
    private List<User> findClosedUserByMobileAndBeforeUser(String mobile, User currentUser) {
        List<User> closedUsers = userDao.findByStatusAndMobileLike(Meta.Status.CLOSED.name(), mobile);
        if (currentUser != null) {
            closedUsers = closedUsers.stream().filter(user -> user.getCreatedAt().before(currentUser.getCreatedAt())).collect(Collectors.toList());
        }
        closedUsers.sort((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()));
        return closedUsers;
    }

    /**
     * 获取用户注销详情(mobile uid同时只能传一个参数)
     *
     * @param mobile 手机号
     * @param uid    uid
     * @return
     */
    public UserCancelDetailInfo getUserCancelDetail(String mobile, String uid) {

        if (StringUtils.isEmpty(mobile) && StringUtils.isEmpty(uid)) {
            return null;
        }

        User newUser = null;
        List<User> historyUsers = null;
        if (StringUtils.isNotEmpty(mobile)) {
            newUser = userDao.findOneByMobileWithAllStatus(mobile);
            if (Objects.equals(switchConfig.getQueryHistoryClosedUserSwitch(), 1)) {
                log.info("查询历史注销用户，新逻辑");
                historyUsers = findClosedUserByMobileAndBeforeUser(mobile, newUser);
            } else {
                historyUsers = userMapper.findClosedUserByMobile(mobile + "_1");
            }
        } else if (StringUtils.isNotEmpty(uid)) {
            User currentUser = userDao.findOneByUid(uid);
            if (currentUser != null) {
                String currentMobile = currentUser.getMobile();
                String realMobile = currentMobile.contains("_") ? currentMobile.substring(0, currentMobile.indexOf("_")) : currentMobile;
                newUser = userDao.findOneByMobileWithAllStatus(realMobile);
                if (Objects.equals(switchConfig.getQueryHistoryClosedUserSwitch(), 1)) {
                    log.info("查询历史注销用户，新逻辑");
                    historyUsers = findClosedUserByMobileAndBeforeUser(realMobile, newUser);
                } else {
                    historyUsers = userMapper.findClosedUserByMobile(realMobile + "_1");
                }
            }
        } else {
            log.warn("不应该走到这里！");
        }

        if (newUser == null && CollectionUtils.isEmpty(historyUsers)) {
            return null;
        }

        UserCancelDetailInfo userCancelDetailInfo = new UserCancelDetailInfo();
        if (newUser != null) {
            userCancelDetailInfo.setNewUid(newUser.getUid());
            userCancelDetailInfo.setNewMobile(newUser.getMobile());
            userCancelDetailInfo.setNewStatus(newUser.getStatus() != null ? newUser.getStatus().name() : null);
            userCancelDetailInfo.setNewUserAvailable(StatusAvailableUtil.userStatusIsAvailable(newUser.getStatus()));
        }
        if (CollectionUtils.isNotEmpty(historyUsers)) {
            User historyUser = historyUsers.get(0);
            userCancelDetailInfo.setHistoryUid(historyUser.getUid());
            userCancelDetailInfo.setHistoryMobile(historyUser.getMobile());
            userCancelDetailInfo.setHistoryStatus(historyUser.getStatus() != null ? historyUser.getStatus().name() : null);
            userCancelDetailInfo.setHistoryUserAvailable(StatusAvailableUtil.userStatusIsAvailable(historyUser.getStatus()));
            // 补充历史所有注销信息。
            if (Objects.equals(switchConfig.getQueryHistoryClosedUserSwitch(), 1)) {
                userCancelDetailInfo.setHistoryClosedUser(historyUsers.stream().map(u -> {
                    UserCancelResp userCancelResp = new UserCancelResp();
                    userCancelResp.setUid(u.getUid());
                    userCancelResp.setMobile(u.getMobile());
                    userCancelResp.setStatus(u.getStatus() == null ? null : u.getStatus().name());
                    userCancelResp.setUserAvailable(StatusAvailableUtil.userStatusIsAvailable(u.getStatus()));
                    return userCancelResp;
                }).collect(Collectors.toList()));
            }
        }
        return userCancelDetailInfo;
    }

    public void saveChangMobileToContactService(User user) {
        if (user != null && StringUtils.isNotBlank(user.getUid()) && StringUtils.isNotBlank(user.getMobile())) {
            if (Objects.equals(configs.getOldCustomeOffline(), 1)) {
                ContactCollectionSaveReq contactCollectionSaveReq = new ContactCollectionSaveReq();
                contactCollectionSaveReq.setUid(user.getUid());
                contactCollectionSaveReq.setSourceSystem("user");
                contactCollectionSaveReq.setSourceScene(ContactSourceSceneEnum.SOURCE_SCENE_MODIFY_REGISTER_MOBILE);
                List<ContactCollectionSaveReq.PhoneInfo> list = new ArrayList<>();
                contactCollectionSaveReq.setPhoneInfoList(list);

                //注册手机号
                ContactCollectionSaveReq.PhoneInfo phoneInfo = new ContactCollectionSaveReq.PhoneInfo();
                phoneInfo.setPhone(user.getMobile());
                phoneInfo.setPhoneType(PhoneTypeEnum.PHONE_TYPE_REGISTER_PHONE);
                phoneInfo.setUseRelation(ContactRelationEnum.USER_RELATION_SELF);

                //获取进件信息。
                UserApplyInfoReq req = new UserApplyInfoReq();
                req.setUid(user.getUid());
                List<UserApplyInfoResp> userApplyInfo = customerDelegator.getUserApplyInfo(req);

                if (CollectionUtils.isNotEmpty(userApplyInfo)) {
                    phoneInfo.setUseName(userApplyInfo.get(0).getName());
                }
                if (StringUtils.isNotBlank(user.getFromAppName())) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("fromAppName", user.getFromAppName());
                    phoneInfo.setExtendInfo(jsonObject.toJSONString());
                }
                list.add(phoneInfo);
                log.info("saveChangMobileToContactService走的新客户中心：{}", JSONObject.toJSONString(contactCollectionSaveReq));
                customerContactFeignClientProxy.saveContactCollection(contactCollectionSaveReq);
            } else {
                ContactSaveForm contactSaveForm = new ContactSaveForm();
                contactSaveForm.setUid(user.getUid());
                contactSaveForm.setSourceSystem("user");
                contactSaveForm.setSourceScene("SOURCE_SCENE_MODIFY_REGISTER_MOBILE");
                List<ContactSaveForm.PhoneInfo> list = new ArrayList<>();
                contactSaveForm.setList(list);

                //注册手机号
                ContactSaveForm.PhoneInfo phoneInfo = new ContactSaveForm.PhoneInfo();
                phoneInfo.setPhone(user.getMobile());
                phoneInfo.setPhoneType("PHONE_TYPE_REGISTER_PHONE");
                phoneInfo.setUserRelation("USER_RELATION_SELF");

                //获取进件信息。
                UserApplyInfoReq req = new UserApplyInfoReq();
                req.setUid(user.getUid());
                List<UserApplyInfoResp> userApplyInfo = customerDelegator.getUserApplyInfo(req);

                if (CollectionUtils.isNotEmpty(userApplyInfo)) {
                    phoneInfo.setUseName(userApplyInfo.get(0).getName());
                }
                if (StringUtils.isNotBlank(user.getFromAppName())) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("fromAppName", user.getFromAppName());
                    phoneInfo.setExtendInfo(jsonObject.toJSONString());
                }
                list.add(phoneInfo);
                log.info("saveChangMobileToContactService走的老客户中心：{}", JSONObject.toJSONString(contactSaveForm));
                personasFeignClient.contactSave(contactSaveForm);
            }

        }
    }

    public void saveToContactService(User user) {
        if (user != null && StringUtils.isNotBlank(user.getUid()) && StringUtils.isNotBlank(user.getMobile())) {
            if (Objects.equals(configs.getOldCustomeOffline(), 1)) {
                ContactCollectionSaveReq contactCollectionSaveReq = new ContactCollectionSaveReq();
                contactCollectionSaveReq.setUid(user.getUid());
                contactCollectionSaveReq.setSourceSystem("user");
                contactCollectionSaveReq.setSourceScene(ContactSourceSceneEnum.SOURCE_SCENE_HB_REGISTER);

                ContactCollectionSaveReq.PhoneInfo phoneInfo = new ContactCollectionSaveReq.PhoneInfo();
                phoneInfo.setPhone(user.getMobile());
                phoneInfo.setPhoneType(PhoneTypeEnum.PHONE_TYPE_REGISTER_PHONE);
                phoneInfo.setUseRelation(ContactRelationEnum.USER_RELATION_SELF);

                if (StringUtils.isNotBlank(user.getFromAppName())) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("fromAppName", user.getFromAppName());
                    phoneInfo.setExtendInfo(jsonObject.toJSONString());
                }
                contactCollectionSaveReq.setPhoneInfoList(Collections.singletonList(phoneInfo));
                log.info("saveToContactService走的新客户中心：{}", JSONObject.toJSONString(contactCollectionSaveReq));
                customerContactFeignClientProxy.saveContactCollection(contactCollectionSaveReq);
            } else {
                ContactSaveForm contactSaveForm = new ContactSaveForm();
                contactSaveForm.setUid(user.getUid());
                contactSaveForm.setSourceSystem("user");
                contactSaveForm.setSourceScene("SOURCE_SCENE_HB_REGISTER");

                ContactSaveForm.PhoneInfo phoneInfo = new ContactSaveForm.PhoneInfo();
                phoneInfo.setPhone(user.getMobile());
                phoneInfo.setPhoneType("PHONE_TYPE_REGISTER_PHONE");
                phoneInfo.setUserRelation("USER_RELATION_SELF");
                if (StringUtils.isNotBlank(user.getFromAppName())) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("fromAppName", user.getFromAppName());
                    phoneInfo.setExtendInfo(jsonObject.toJSONString());
                }
                contactSaveForm.setList(Collections.singletonList(phoneInfo));
                log.info("saveToContactService走的老客户中心：{}", JSONObject.toJSONString(contactSaveForm));
                personasFeignClient.contactSave(contactSaveForm);
            }
        }
    }

    /**
     * 号码服务增量数据同步开始的时间节点
     *
     * @return
     */
    public boolean contactIncrementStart() {
        String contactIncrementTime = configs.getContactIncrementTime();
        DateTime dateTime = cn.hutool.core.date.DateUtil.parseDateTime(contactIncrementTime);
        return new Date().after(dateTime);
    }

    public String getFirstLoginChannel(String uid) {
        UserLoginRecord firstLoginByUid = userLoginRecordMapper.getFirstLoginByUid(uid);
        if (firstLoginByUid == null) {
            return null;
        }
        String appName = firstLoginByUid.getAppName();
        String convertAppType = configs.getFirstChannelConvert().get(appName);
        if (StringUtils.isEmpty(convertAppType)) {
            return appName;
        }
        return convertAppType;
    }

    public Date getFirstLoginDateByUid(String uid) {
        User oneByUid = userDao.findOneByUid(uid);
        if (oneByUid == null) {
            return null;
        }


        Map<String, String> api = configs.getApiChannelListConfig().get("all_api");
        if (api != null && api.containsKey(oneByUid.getFromAppName())) {
            return oneByUid.getCreatedAt();
        }


        UserLoginRecord firstLoginByUid = userLoginRecordMapper.getFirstLoginByUid(uid);
        if (firstLoginByUid == null) {
            return null;
        }
        return firstLoginByUid.getCreatedAt();
    }

    /**
     * 用户最新使用登陆成功的设备cjjid和上次登录成功的设备是否一致
     *
     * @param uid
     * @return
     */
    public Integer queryLastestCjjIdIsSame(String uid) {
        List<UserLoginRecord> userLoginRecords = userLoginRecordMapper.selectByUid(uid);
        if (userLoginRecords.isEmpty() || userLoginRecords.size() < 2) {
            return -1;
        }
        return Objects.equals(userLoginRecords.get(0).getCjjId(), userLoginRecords.get(1).getCjjId()) ? 1 : 0;
    }

    /**
     * 用户最新使用app登陆成功的设备cjjid和上次登录成功的设备是否一致
     *
     * @param uid
     * @return
     */
    public Integer queryLastestAppCjjIdIsSame(String uid) {
        List<UserLoginRecord> userLoginRecords = userLoginRecordMapper.selectHbByUid(uid);
        if (userLoginRecords.isEmpty() || userLoginRecords.size() < 2) {
            return -1;
        }
        return Objects.equals(userLoginRecords.get(0).getCjjId(), userLoginRecords.get(1).getCjjId()) ? 1 : 0;
    }

    public List<UserLoginRecord> queryLastestAppUserLoginRecord(String uid) {
        return userLoginRecordMapper.selectHbByUid(uid);
    }


    public UserLoginRecord queryLastestNoAppRecord(String uid) {
        return userLoginRecordMapper.selectLastNoHbByUid(uid);
    }

    public UserCountBo userCountByPhoneNumber(String uid) {
        // 当前uid使用的手机号
        User user = userDao.findOneByUid(uid);
        if (user == null || StringUtils.isBlank(user.getMobile())) {
            return new UserCountBo();
        }
        // 获取正在的手机号
        String mobile = user.getMobile().split("_")[0];
        // 根据手机号查询用户信息
        List<User> byMobileLike = userDao.findByMobileLike(mobile);
        // 排除掉自己
//        byMobileLike = byMobileLike.stream().filter(user1 -> !Objects.equals(user1.getUid(), uid)).collect(Collectors.toList());

        UserCountBo userCountBo = new UserCountBo();
        for (User user1 : byMobileLike) {
            if (user1.getStatus() == Meta.Status.CLOSED) {
                userCountBo.setClosedCount(userCountBo.getClosedCount() + 1);
            }
            // 测试点
            if (user1.getStatus() == null || user1.getStatus() == Meta.Status.NO_PASSWORD || user1.getStatus() == Meta.Status.NORMAL) {
                userCountBo.setNormalCount(userCountBo.getNormalCount() + 1);
            }
        }
        return userCountBo;
    }


    public Date getLatestSessionUpdatedAtByUid(String uid) {
        Session latestSessionByUid = sessionMapper.getLatestSessionByUid(uid);
        if (latestSessionByUid == null) {
            return null;
        } else {
            return latestSessionByUid.getUpdatedAt();
        }
    }


    /**
     * 根据手机号查询所有用户信息
     *
     * @param mobile 手机号
     * @return 响应
     */
    public List<UserV2> getALLUserByMobileLike(String mobile) {
        // 当前uid使用的手机号
        List<User> allByMobileLike = userDao.findALLByMobileLike(mobile);
        return allByMobileLike.stream().map(u -> {
            UserV2 userV2 = new UserV2();
            BeanUtils.copyProperties(u, userV2);
            userV2.setRegisterAt(u.getCreatedAt());
            userV2.setCloseAt(u.getUpdatedAt());
            return userV2;
        }).collect(Collectors.toList());
    }

    /**
     * 释放手机号
     *
     * @param uid uid
     */
    public void releaseMobile(String uid) {
        User oneByUid = userDao.findOneByUid(uid);
        if (oneByUid == null) {
            throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS,ErrorMsgs.ERR_USER_NOT_EXISTS);
        }
        if (!StatusAvailableUtil.userStatusIsAvailable(oneByUid.getStatus())) {
            throw new CjjClientException(ErrorCodes.USER_STATUS_UN_SUPPORT, ErrorMsgs.USER_STATUS_UN_SUPPORT_MSG,ErrorMsgs.USER_STATUS_UN_SUPPORT_MSG);
        }

        // 记录session过期原因
        sessionExpireReasonService.releaseMobile(oneByUid.getUid());
        // 解除微信绑定
        DoubleWriterUtils.doubleWriterNoReturn(
                "ChangeMobileService.handleChangeMobileUserData"
                , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                , ()-> weixinUserLoginService.unbind(oneByUid.getUid())
                , ()-> weixinUserLoginThirdPartyService.unbind(oneByUid.getUid())
        );

        // 将第三方账户的绑定关系解绑。
        thirdUserLoginService.miniAppAutoUnBindThirdPartyPlatformUser(Collections.singletonList(oneByUid.getUid()));

        // 退出该用户前，发送退出登录事件
        logoutEventService.sendLogOutEvent(oneByUid.getUid());
        // 退出该用户
        sessionMapper.deleteSessionByUid(oneByUid.getUid());
        longSessionMapper.deleteByUid(oneByUid.getUid());

        // 修改状态
        userDao.updateStatusByUid(uid, Meta.Status.MOBILE_INVALID.name());
        userRegistryDao.updateStatusByUid(Meta.Status.MOBILE_INVALID.name(), uid);
    }
    /**
     * 用户注销接口
     *
     * @param closeReq 注销请求
     */
    public void closeUser(CloseReq closeReq) {
        User oneByUid = userDao.findOneByUid(closeReq.getUid());
        if (oneByUid == null) {
            throw new CjjClientException(422, "用户不存在");
        }
        if (!StatusAvailableUtil.userStatusIsAvailable(oneByUid.getStatus())) {
            throw new CjjClientException(422, "用户状态不正确");
        }

        List<CustomerInfo> customerInfoList = new ArrayList<>();
        CustomerInfo customerInfo = new CustomerInfo();
        customerInfo.setUid(closeReq.getUid());
        customerInfo.setPhoneNumber(oneByUid.getMobile());
        customerInfoList.add(customerInfo);

        Map<String, Object> messages = new HashMap<>();
        messages.put("customerInfoList", customerInfoList);
        msgQueueConsumer.handleCloseAccountMsg(messages);
    }

    /**
     * 设置用户个性化推荐
     *
     * @param uid             uid
     * @param recommendSwitch 个性化推荐开关
     */
    public void updateUserRecommendSwitch(String uid, String recommendSwitch) {
        User user = new User();
        user.setUid(uid);
        user.setRecommendSwitch(recommendSwitch);
        userExtendInfoService.saveOrUpdateUserExtendInfo(user);
    }

    /**
     * 获取用户个性化推荐
     *
     * @param uid uid
     * @return 个性化推荐开关
     */
    public String getUserRecommendSwitch(String uid) {
        return userExtendInfoService.getRecommendSwitch(uid);
    }
}
