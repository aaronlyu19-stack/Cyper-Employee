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

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.domain.App;
import cn.caijiajia.user.domain.AppChannel;
import cn.caijiajia.user.domain.AppChannelAndBaseName;
import cn.caijiajia.user.form.SaveAppForm;
import cn.caijiajia.user.service.AppService;
import cn.caijiajia.user.utils.DataSourceUtil;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author QianMee
 *
 */
@RestController
public class AppController {

    @Autowired
    private AppService appService;

    @Value("${td.callback.secret}")
    private String tdCallbackSecret;

    /**
     * <pre>
     * APP启动时收集设备信息
     *
     * 接口路径：/apps
     *
     * 输入参数：
     * cjjId|String|M|36位UUID，客户端安装时自动生成
     * innerAppVersion|int|M|客户端内部版本号,用于判断升级操作
     * osName|String|M|手机操作系统, a-android, i-iOS,用户判断升级操作
     * tdId|String|M|腾云ID
     * pushProvider|String|M|推送提供商
     * deviceToken|String|M|推送设备号
     * idfaUUID|String|O|针对iOS
     *
     * post body example:
     * {
     *	    "cjjId":"1234567890",
     *	    "innerAppVersion":1,
     *	    "osName":"a",
     *	    "tdId":"test-tdid",
     *	    "deviceToken":"test-deviceToken",
     *	    "pushProvider":"getui"
     *    }
     *
     * 输出参数：
     * 无
     *
     * </pre>
     * @return
     */
    @RequestMapping(value = "/apps", method = RequestMethod.POST)
    public void saveApp(@Valid @RequestBody SaveAppForm saveAppForm) {
        appService.saveApp(saveAppForm.getCjjId(), saveAppForm.getInnerAppVersion(),
                saveAppForm.getTdId(), saveAppForm.getOsName(), saveAppForm.getPushProvider(),
                saveAppForm.getDeviceToken(), saveAppForm.getIdfaUUID(), saveAppForm.getImei(), saveAppForm
                        .getBuiltInChannel(), saveAppForm.getOaid(), saveAppForm.getAndroidId());
    }

    /**
     * 处理 TD 激活事件回调
     * @param request 请求体
     */
    @RequestMapping(value = "/tdCallback", method = RequestMethod.GET)
    public void tdCallback(HttpServletRequest request) {
        String secret = request.getParameter("secret");
        if (secret == null || !secret.equals(tdCallbackSecret)) {
            throw new CjjClientException(ErrorCodes.ERR_TD_CALLBACK_SECRET_NOT_CORRECT, ErrorMsgs.ERR_TD_CALLBACK_SECRET_NOT_CORRECT);
        }

        DataSourceUtil.setDataSourceByAppName(request.getParameter("appName"), false);
        ParameterThreadLocal.setRequestChannel(request.getParameter("appName"));

        Date activatedAt = null;
        if (request.getParameter("activatedAt") != null) {
            activatedAt = new Date(Long.parseLong(request.getParameter("activatedAt")));
        }
        Date clickTime = null;
        if (request.getParameter("CLICKTIME") != null) {
            clickTime = new Date(Long.parseLong(request.getParameter("CLICKTIME")));
        }
        AppChannel appChannel = new AppChannel(request.getParameter("tdid"), request.getParameter("appName"), request.getParameter("spreadUrl"),
                request.getParameter("spreadName"), request.getParameter("channelPackageId"), activatedAt);
        appChannel.setClickTime(clickTime);

        appService.tdCallback(appChannel);
    }


    /**
     * 获取用户 APP 的激活渠道信息 (用户需为登录状态)
     * 注：内部调用，否则需要加 session 验证
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/appChannel", method = RequestMethod.GET)
    public AppChannel getAppChannel(@RequestParam("uid") String uid, @RequestParam("appName") String appName) {
        DataSourceUtil.setDataSourceByAppName(appName, false);
        return appService.getAppChannel(uid, appName);
    }

    @RequestMapping(value = "/deviceid/query", method = RequestMethod.GET)
    public String queryDeviceId(@RequestParam("uid") String uid, @RequestParam("appName") String appName) {
        DataSourceUtil.setDataSourceByAppName(appName, false);
        return appService.queryDeviceIdByUidAndAppName(uid, appName);
    }

    /**
     * 获取用户 APP 的激活渠道信息
     * @param uid
     * @param cjjId
     * @return
     */
    @RequestMapping(value = "/v2/appChannel", method = RequestMethod.GET)
    public AppChannel getAppChannelV2(@RequestParam("uid") String uid, @RequestParam("cjjId") String cjjId) {
        DataSourceUtil.setDataSourceByUserId(uid);
        return appService.getAppChannelV2(uid, cjjId);
    }

    /**
     * 根据用户首次登陆信息获取用户激活渠道信息
     *
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/firstlogin/appChannel", method = RequestMethod.GET)
    public AppChannel getAppChannelByLoginRecord(@RequestParam("uid") String uid, @RequestParam("appName") String appName) {
        DataSourceUtil.setDataSourceByAppName(appName, false);
        DataSourceUtil.setDataSourceByUserId(uid);
        return appService.getAppChannelByLoginRecord(uid, appName);
    }

    /**
     * 根据用户首次登陆信息获取用户激活渠道信息
     *
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/firstlogin/app", method = RequestMethod.GET)
    public AppChannelAndBaseName getAppByLoginRecord(@RequestParam("uid") String uid, @RequestParam(value = "appName",required = false) String appName, @RequestParam(value ="appNameList",required = false) List<String> appNameList) {
        DataSourceUtil.setDataSourceByAppName(appName, !Strings.isNotBlank(appName));
        DataSourceUtil.setDataSourceByUserId(uid);
        return appService.getAppByLoginRecord(uid, appName,appNameList);
    }

    /**
     * 根据用户首次登陆信息获取用户激活渠道信息
     *
     * @param uid
     * @param appNames
     * @return
     */
    @RequestMapping(value = "/exact/firstlogin/appChannel", method = RequestMethod.GET)
    public AppChannel getAppChannelByExactFirstLoginRecord(@RequestParam("uid") String uid, @RequestParam("appNames") String appNames) {
        DataSourceUtil.setDataSourceByAppName(null, true);
        DataSourceUtil.setDataSourceByUserId(uid);
        List<String> appNameList = null;
        if(StringUtils.isNotBlank(appNames)){
            appNameList = Arrays.asList(appNames.split(","));
        }
        return appService.getAppChannelByExactFirstLoginRecord(uid, appNameList);
    }

    /**
     * @author Fcb
     * @date 2019-05-21
     * @params [idfa, appName]
     * @return java.lang.Integer
     * @description 提供给积分墙的实时撞库接口，返回用户激活app数
     */
    @RequestMapping(value = "/idfa/appCount", method = RequestMethod.GET)
    @ApiOperation(value = "根据idfa和appname查询设备激活的app数")
    public Integer getAppCountByIdfaAndAppname(@RequestParam("idfa") String idfa, @RequestParam("appName") String appName) {
        DataSourceUtil.setDataSourceByAppName(appName, false);
        return appService.getAppCount(idfa, appName);
    }

    @GetMapping("getAppsByCjjIdAndAppName")
    public List<App> getAppsByCjjIdAndAppName(@RequestParam("cjjId") String cjjId, @RequestParam(value = "appName", required = false) String appName) {
        return appService.getAppsByCjjIdAndAppName(cjjId, appName);
    }

}
