/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2016 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.producer;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.common.msg.DoubleWriteMsg;
import cn.caijiajia.user.common.msg.LoginMsg;
import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.producer.msg.EsignMsg;
import cn.caijiajia.user.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author Elliott
 */
@Component
public class UserEventsProducer {

    private static Logger logger = LoggerFactory.getLogger(UserEventsProducer.class);

    @Resource(name = "asyncRabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Autowired
    private Configs configs;
    @Autowired
    private EventProducer eventProducer;

    /**
     * 签协议
     * @param msgs
     */
    public void sendEsignMsgs(List<EsignMsg> msgs){
        try {
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_ESIGN_CONTRACT, null, msgs);
            String msgBody = JSON.toJSONString(msgs);
            logger.info("push esign msg into queue: {}", msgBody);
        } catch (Exception e) {
            logger.error("Failed to push esign msg into queue: " + JSON.toJSONString(msgs), e);
        }
    }

    public void sendSignUp(String uid, String mobile, String referer) {
        this.sendSignUp(uid, mobile, referer, null, null, null, null);
    }

    /**
     * @param uid
     * @param mobile
     * @param referer
     * @param cjjId
     * @param tdId
     * @param deviceId idfa or imei
     */
    public void sendSignUp(String uid, String mobile, String referer, String cjjId, String tdId, String deviceId, String inviteCode) {
        Map<String, Object> signUpMsg = Maps.newHashMap();
        signUpMsg.put("msgId", uid + "_signup");
        signUpMsg.put("uid", uid);
        signUpMsg.put("appName", ParameterThreadLocal.getRequestChannel());
        signUpMsg.put("platform", ParameterThreadLocal.getOs());
        signUpMsg.put("innerAppVersion", ParameterThreadLocal.getIv());
        signUpMsg.put("trigger", UserConstants.USEREVENT_SIGNUP);
        signUpMsg.put("mobile", mobile);
        signUpMsg.put("referer", referer);
        signUpMsg.put("cjjId", cjjId);
        signUpMsg.put("tdId", tdId);
        signUpMsg.put("deviceId", deviceId);
        signUpMsg.put("signUpAt", new Date());
        signUpMsg.put("channel", ParameterThreadLocal.getTrackingCampaign());
        if (!StringUtils.isBlank(inviteCode)) {
            signUpMsg.put("inviteCode", inviteCode);
        }

        try {
            if (Objects.equals(configs.getEventsMigration(), 0)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_SIGNUP, null, signUpMsg);
            }else{
                logger.info("user.exchange.signUp切事件平台:{}", signUpMsg);
                eventProducer.send("system_atom_register", System.currentTimeMillis(), uid, signUpMsg);
            }
        } catch (Exception e) {
            logger.error("Failed to push signUp msg into queue: " + JSON.toJSONString(signUpMsg), e);
        }
    }

    /**
    * @author Fcb
    * @date 2019-12-18
    * @description 发送api注册消息，供魔方抽数用
    */
    public void signUpWithApi(String uid, String mobile) {
        try {
            Map<String, Object> msg = Maps.newHashMap();
            // 注：下述参数放入map的顺序要在上面语句之后，避免被覆盖
            msg.put("msgId", uid + "_signup");
            msg.put("uid", uid);
            msg.put("mobile", mobile);
            msg.put("requestChannel", ParameterThreadLocal.getRequestChannel());
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_SIGNUPWITHAPI, null, msg);
        } catch (Exception e) {
            logger.warn("Failed to push api signup msg into queue: ", e);
        }
    }

    public void sendRegisteredUserSignUpAgain(String uid, String mobile, Date signUpAt) {
//        Map<String, Object> msg = Maps.newHashMap();
//
//        msg.put("innerAppVersion", ParameterThreadLocal.getIv());
//        msg.put("appName", ParameterThreadLocal.getRequestChannel());
//        msg.put("channel", ParameterThreadLocal.getTrackingCampaign());
//        msg.put("platform", ParameterThreadLocal.getOs());
//
//        msg.put("uid", uid);
//        msg.put("cjjId", ParameterThreadLocal.getCjjId());
//
//        msg.put("signUpAt", signUpAt);
//        msg.put("mobile", mobile);
//        msg.put("trigger", UserConstants.USEREVENT_REGISTERED_USER_SIGNUP_AGAIN);


    }

    public void sendDeviceActivationMsg(Map<String, Object> activateMsg) {
        try {
            if (Objects.equals(configs.getEventsMigration(), 0)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_ACTIVATE_DEVICE, null, activateMsg);
            }else{
                logger.info("user.exchange.activateDevice切事件平台:{}", activateMsg);
                eventProducer.send("system_atom_dsp_activate_device", System.currentTimeMillis(), activateMsg.get("cjjId").toString(), activateMsg);
            }
        } catch (Exception e) {
            logger.warn("Failed to push activate msg into queue: msg = " + JSON.toJSONString(activateMsg), e);
        }
    }

    public void sendFistLoginOnApp(String uid, String appName, String mobile, Long firstLoginAt, DeviceInfo deviceInfo, String oaid) {
        try {
            Map map = new HashMap();
            map.put("uid", uid);
            map.put("appName", appName);
            map.put("trigger", UserConstants.USEREVENT_FIRST_LOGIN_ON_APP);
            map.put("mobile", mobile);
            map.put("firstLoginAt", firstLoginAt);
            map.put("osName", deviceInfo.getOsName());
            map.put("imei", deviceInfo.getImei());
            map.put("idfaUuid", deviceInfo.getIdfaUuid());
            map.put("androidId", deviceInfo.getAndroidId());
            map.put("oaid", oaid);
            if (Objects.equals(configs.getEventsMigration(), 0)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_FIRST_LOGIN_ON_APP, null, map);
            }else{
                logger.info("user.exchange.firstLoginOnApp切事件平台:{}", map);
                eventProducer.send("usr_1st_lgn", System.currentTimeMillis(), uid, map);
            }
        } catch (Exception e) {
            logger.warn("Failed to push first login msg into queue: " + uid + ",appName:" + appName, e);
        }
    }

    public void sendWeixinBindAccount(String uid, String bindFrom, String openId, String unionId) {
        Date date = new Date();
        HashMap<String, Object> params = Maps.newHashMap();
        params.put("uid", uid);
        params.put("ubindFromid", bindFrom);
        params.put("openId", openId);
        params.put("unionId", unionId);
        params.put("operateAt", date);
        params.put("operateAtStr", DateUtil.convert2Str(date, DateUtil.NYRSFM_1));
        try {
            if (Objects.equals(configs.getEventsMigration(), 0)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_WEIXIN_BIND_ACCOUNT, null, params);
            }else{
                logger.info("user.exchange.weixinBindAccount切事件平台:{}", params);
                eventProducer.send("usr_bnd_wx", System.currentTimeMillis(), uid, params);
            }
        } catch (Exception e) {
            logger.warn("Failed to push weixinBindAccount msg into queue: msg = " + JSON.toJSONString(params), e);
        }
    }

    public void sendWeixinFollow(Map<String, Object> params) {
        try {
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_WEIXIN_FOLLOW, null, params);
        } catch (Exception e) {
            logger.warn("Failed to push weixinFollow msg into queue: msg = " + JSON.toJSONString(params), e);
        }
    }

    public void sendLoginMsg(LoginMsg msg) {
        try {
            if (Objects.equals(configs.getEventsMigration(), 0)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_LOGIN_EVENT, null, msg);
            }else{
                logger.info("dataanalysis.exchange.loginEvent切事件平台:{}", msg);
                eventProducer.send("system_atom_login", System.currentTimeMillis(), msg.getUid(), msg);
            }
        } catch (Exception e) {
            logger.warn("Failed to push login msg into queue: ", e);
        }
    }

    public void createLatteUser(String appName, String uid, String mobile, DeviceInfo deviceInfo) {
        try {
            Map<String, Object> msg = Maps.newHashMap();
            if (deviceInfo != null) {
                msg.putAll((JSONObject) JSON.toJSON(deviceInfo));
            }
            // 注：下述参数放入map的顺序要在上面语句之后，避免被覆盖
            msg.put("uid", uid);
            msg.put("mobile", mobile);
            msg.put("requestChannel", appName);
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_CREATE_LATTE_USER, null, msg);
        } catch (Exception e) {
            logger.warn("Failed to push create latte user msg into queue: ", e);
        }
    }

    public void latteLogin(String appName, String uid, String mobile, DeviceInfo deviceInfo) {
        try {
            Map<String, Object> msg = Maps.newHashMap();

            if (deviceInfo != null) {
                msg.putAll((JSONObject) JSON.toJSON(deviceInfo));
            }
            // 注：下述参数放入map的顺序要在上面语句之后，避免被覆盖
            msg.put("uid", uid);
            msg.put("mobile", mobile);
            //消息体里没有带r_c公共参数，需要手动带一下
            msg.put("requestChannel", appName);
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_LATTE_LOGIN, null, msg);
        } catch (Exception e) {
            logger.warn("Failed to push latte login msg into queue: ", e);
        }
    }


    public void closeAccount(String uid, String mobile) {
        try {
            Map<String, Object> msg = Maps.newHashMap();
            msg.put("uid", uid);
            msg.put("mobile", mobile);
            msg.put("closedTime", new Date());
            eventProducer.send("usr_acct_clos", System.currentTimeMillis(), uid, msg);
        } catch (Exception e) {
            logger.warn("Failed to push close account msg into queue: ", e);
        }
    }

    public void closeAccount(HashMap<String, String> mobileToUid) {
        try {
            List<Map<String, String>> msg = new ArrayList<>();
            if(!CollectionUtils.isEmpty(mobileToUid)) {
                Date closedTime = new Date();
                for(Map.Entry<String, String> entry : mobileToUid.entrySet()) {
                    Map subMsg = Maps.newHashMap();
                    subMsg.put("uid", entry.getValue());
                    subMsg.put("mobile", entry.getKey());
                    subMsg.put("closedTime", closedTime);
                    msg.add(subMsg);
                }
            }
            if (!CollectionUtils.isEmpty(msg)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_CLOSE_ACCOUNT, null, msg);
            } else {
                logger.warn("close account msg is empty");
            }
        } catch (Exception e) {
            logger.warn("Failed to push close account msg into queue: ", e);
        }
    }

    /**
     ** oaid在用户首次激活设备时并不一定能获取到，后续更新设备信息时，oaid从无到有，发送此信息
     */
    public void sendFillDeviceOaidMsg(Map<String, Object> fillOaidMsg) {
        try {
            if (!CollectionUtils.isEmpty(fillOaidMsg)) {
                rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_FILL_DEVICEOAID, null, fillOaidMsg);
            } else {
                logger.warn("fill device oaid msg is empty");
            }
        } catch (Exception e) {
            logger.warn("Failed to push fill device oaid msg into queue: ", e);
        }
    }

    /**
     * 密码错误过后给用户发通知
     * @param uid
     */
    public void wrongPswdNoti(String uid, int wrongTimes) {
        try {
            Map<String, String> msg = new HashMap<>();
            msg.put("uid", uid);
            msg.put("trigger", UserConstants.TRIGGER_WRONG_PSWD_TO_THRESHOLD);
            msg.put("wrongTimes", wrongTimes + "");
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_WRONG_PSWD, null, msg);
        } catch (Exception e) {
            logger.warn("Failed to send msg of wrong pwsd to threshold", e);
        }
    }

    /**
     * 用户中心客户中心双写
     */
    public void doubleWrite(DoubleWriteMsg msg) {
        try {
            msg.setTrigger(UserConstants.EXCHANGE_DOUBLE_WRITE);
            rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_DOUBLE_WRITE, null, msg);
        } catch (Exception e) {
            logger.warn("Failed to send msg of wrong pwsd to threshold", e);
        }
    }
}
