/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.mapper.*;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.utils.Utils;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author Elliott
 */
@Service
public class AppService {

    private static Logger logger = LoggerFactory.getLogger(AppService.class);

    @Autowired
    private AppMapper appMapper;

    @Autowired
    private AppChannelMapper appChannelMapper;

    @Autowired
    private UserChannelMapper userChannelMapper;

    @Autowired
    private SessionMapper sessionMapper;

    @Autowired
    private UserLoginRecordMapper userLoginRecordMapper;

    @Autowired
    private UserEventsProducer userEventsProducer;

    /**
     * 保存设备信息,生成App表 更多设备信息（Device）需要通过日志处理进行更新
     *
     * @param cjjId
     * @param innerAppVersion
     * @param tdid
     * @param osName
     * @param pushProvider
     * @param deviceToken
     * @param idfaUUID
     * @param imei
     * @param builtInChannel
     */
    public void saveApp(String cjjId, int innerAppVersion, String tdid, String osName, String pushProvider,
                        String deviceToken, String idfaUUID, String imei, String builtInChannel, String oaid, String androidId) {

        String appName = ParameterThreadLocal.getRequestChannel();
        // 收集设备信息
        App app = appMapper.getAppByCjjId(cjjId, appName);
        Date currentDate = Utils.getCurrentDate();
        Map<String, Object> deviceInfo = fillDeviceInfo(osName, appName, idfaUUID, imei, cjjId, builtInChannel, currentDate, oaid, androidId);
        if (app == null) {
			appMapper.addApp(new App(cjjId, innerAppVersion, osName, tdid, deviceToken, pushProvider,
					currentDate, idfaUUID, appName, imei, oaid));
			logger.info("Add New Device : cjjId = {}" , cjjId);
            try {
                int idfaCount = "i".equals(osName) ? appMapper.countAppLimit2(idfaUUID, appName) : 0;
                if (idfaCount <= 1) /*上边插入了一条数据，所以至少有一条，android暂时先不比较imei*/ {
                    userEventsProducer.sendDeviceActivationMsg(deviceInfo);
                }
            } catch (Exception e) {
                logger.warn("Faild to activate device. cjjId = " + cjjId, e);
            }
        } else if (app.getInnerAppVersion() != innerAppVersion || !StringUtils.equals(app.getOsName(), osName)
                || !StringUtils.equals(app.getPushProvider(), pushProvider)
                || !StringUtils.equals(app.getDeviceToken(), deviceToken) || !StringUtils.equals(app.getTdId(), tdid)
                || !StringUtils.equals(app.getIdfaUUID(), idfaUUID) || !StringUtils.equals(app.getImei(), imei)
                || !StringUtils.equals(app.getOaid(), oaid)) {
            appMapper.updateApp(new App(app.getCjjId(), innerAppVersion, osName, tdid, deviceToken, pushProvider,
                    app.getCreatedAt(), idfaUUID, appName, imei, oaid));
            //由于客户端异步获取oaid，oaid在首次登陆时可能为空，出现这种情况时补发消息给下游系统
            if (StringUtils.isNotEmpty(oaid) && StringUtils.isEmpty(app.getOaid())){
                userEventsProducer.sendFillDeviceOaidMsg(deviceInfo);
            }
        }

    }

    /**
    * @author Fcb
    * @date 2019-10-11
    * @description 填充设备信息为Map
    */
    private Map<String, Object> fillDeviceInfo(String osName, String appName, String idfa, String imei, String cjjId, String builtInChannel, Date createdAt, String oaid, String androidId) {
        Map<String, Object> deviceInfoMsg = Maps.newHashMap();
        deviceInfoMsg.put("osName", osName);
        deviceInfoMsg.put("appName", appName);
        deviceInfoMsg.put("idfa", idfa);
        deviceInfoMsg.put("imei", imei);
        deviceInfoMsg.put("cjjId", cjjId);
        deviceInfoMsg.put("builtInChannel", builtInChannel);
        deviceInfoMsg.put("createdAt", createdAt);
        deviceInfoMsg.put("oaid", oaid);
        deviceInfoMsg.put("androidId", androidId);
        return deviceInfoMsg;
    }

    /**
     * 处理 TD 激活事件回调
     *
     * @param appChannel
     */
    public void tdCallback(AppChannel appChannel) {
        try {
            appChannelMapper.save(appChannel);
        } catch (Exception e) {
            // 不将该异常返回给第三方
            // logger.warn("Failed to process td callback.", e);
        }
    }

    /**
     * 获取用户APP激活时的渠道信息
     *
     * @param uid
     * @param appName
     * @return
     */
    public AppChannel getAppChannel(String uid, String appName) {
        Session session = sessionMapper.findSessionByUidAndAppName(uid, appName);

        if (session != null) {
            return appChannelMapper.getAppChannelByCjjIdAndAppName(session.getDeviceId(), appName);
        } else {
            return null;
        }
    }

    /**
     * uid和appName查询deviceId
     * @param uid uid
     * @param appName appName
     * @return String
     */
    public String queryDeviceIdByUidAndAppName(String uid, String appName) {
        Session session = sessionMapper.findSessionByUidAndAppName(uid, appName);

        if (session != null) {
            return session.getDeviceId();
        }

        return null;
    }
    /**
     * 获取用户APP激活时的渠道信息
     *
     * @param uid uid
     * @param cjjId cjjId
     * @return AppChannel
     */
    public AppChannel getAppChannelV2(String uid, String cjjId) {
        String channel = userChannelMapper.getUserChannel(uid);

        if (StringUtils.isNotBlank(channel)) {
            return new AppChannel(null, null, null,
                    null, channel, null);
        } else {
            return appChannelMapper.getAppChannelByCjjIdAndAppName(cjjId, "hb" /*暂时只查还呗*/);
        }
    }

    /**
     * 根据用户首次登陆信息获取激活渠道信息
     *
     * @param uid
     * @param appName
     * @return
     */
    public AppChannel getAppChannelByLoginRecord(String uid, String appName) {
        UserLoginRecord userLoginRecord = userLoginRecordMapper.getFuzzyFirstLoginRecord(uid, appName + "%");
        return this.getAppChannelByLoginRecord(userLoginRecord);
    }

    /**
     * 根据用户首次登陆信息获取激活渠道信息用于后续计算
     *
     * @param uid
     * @param appName
     * @return
     */
    public AppChannelAndBaseName getAppByLoginRecord(String uid, String appName, List<String> appNameList) {
        AppChannelAndBaseName appChannelAndBaseName = new AppChannelAndBaseName();
        UserLoginRecord userLoginRecord;
        //根据appName做模糊匹配还是精准匹配
        if(Strings.isNotBlank(appName)){
            userLoginRecord = userLoginRecordMapper.getFuzzyFirstLoginRecord(uid, appName + "%");
        }else {
            userLoginRecord = userLoginRecordMapper.getExactFirstLoginRecord(uid, appNameList);
        }
        //如果没有首登记录则直接返回null
        if (userLoginRecord == null) {
            return null;
        } else {
            //根据首登表中的appName做逻辑处理
            if (StringUtils.isNotBlank(userLoginRecord.getAppName())) {
                String baseAppName = userLoginRecord.getAppName();
                if (userLoginRecord.getAppName().startsWith("hb")) {
                    baseAppName = "hb";
                }
                if (userLoginRecord.getAppName().startsWith("advisor")) {
                    baseAppName = "advisor";
                }
                //取app表中的数据
                App app = appMapper.getAppByCjjIdAndAppName(userLoginRecord.getCjjId(), baseAppName);
                if (app != null) {
                    BeanUtils.copyProperties(app,appChannelAndBaseName);
                    appChannelAndBaseName.setBaseName(baseAppName);
                    return appChannelAndBaseName;
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
    }

    /**
     * 根据用户首次登陆信息获取激活渠道信息
     *
     * @param uid
     * @param appNameList
     * @return
     */
    public AppChannel getAppChannelByExactFirstLoginRecord(String uid, List<String> appNameList) {
            UserLoginRecord userLoginRecord = userLoginRecordMapper.getExactFirstLoginRecord(uid, appNameList);
            return this.getAppChannelByLoginRecord(userLoginRecord);
    }

    private AppChannel getAppChannelByLoginRecord(UserLoginRecord userLoginRecord){
        if (userLoginRecord == null) {
            return null;
        } else {
            if (StringUtils.isNotBlank(userLoginRecord.getAppName())) {
                String baseAppName = userLoginRecord.getAppName();
                if (userLoginRecord.getAppName().startsWith("hb")) {
                    baseAppName = "hb";
                }
                if (userLoginRecord.getAppName().startsWith("advisor")) {
                    baseAppName = "advisor";
                }
                App app = appMapper.getAppByCjjIdAndAppName(userLoginRecord.getCjjId(), baseAppName);
                if (app != null) {
                    return appChannelMapper.getAppChannelByTdIdAndAppName(app.getTdId(), baseAppName);
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
    }

    /**
     * 查看指定的idfa是不是在用户设备表里已存在
     *
     * @param idfa
     * @return
     */
    public boolean checkIfIdfaExists(String idfa) {
        return appMapper.countAppLimit2(idfa, null) > 0;
    }

    /**
     * @return java.util.Map<java.lang.String               ,               java.lang.Integer>
     * @author Fcb
     * @date 2019-05-21
     * @params [idfa, appName]
     * @description 根据idfa和appName获得用户激活的app数
     */
    public Integer getAppCount(String idfa, String appName) {
        return appMapper.countApp(idfa, appName);
    }

    public String getOaidByCjjIdAndAppName(String cjjId, String appName) {
        App app = appMapper.getAppByCjjId(cjjId, appName);

        return null != app ? app.getOaid() : null;
    }

    public List<App> getAppsByCjjIdAndAppName(String cjjId, String appName) {
        if(StringUtils.isBlank(appName)){
            return appMapper.getAppsByCjjId(cjjId);
        }else{
            App appByCjjId = appMapper.getAppByCjjId(cjjId, appName);
            return Collections.singletonList(appByCjjId);
        }
    }


}
