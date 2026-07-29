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

import cn.caijiajia.user.common.resp.UserLoginRecordResp;
import cn.caijiajia.user.service.UserService;
import cn.caijiajia.user.utils.DataSourceUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class UserLoginRecordController {

    @Autowired
    private UserService userService;

    /**
     * 根据uid和appName获取用户首次登陆的信息
     *
     * @param uid
     * @param appName
     * @return
     */
    @RequestMapping(value = "/login/first/record", method = RequestMethod.GET)
    public UserLoginRecordResp getFirstLoginRecord(@RequestParam String uid, @RequestParam String appName) {
        DataSourceUtil.setDataSourceByAppName(appName, false);
        DataSourceUtil.setDataSourceByUserId(uid);
        return userService.getFirstLoginRecord(uid, appName);
    }

    /**
     * 根据uid和appName列表精确获取用户首次登陆的信息
     *
     * @param uid
     * @param appNames
     * @return
     */
    @RequestMapping(value = "/exact/login/first/record", method = RequestMethod.GET)
    public UserLoginRecordResp getExactFirstLoginRecord(@RequestParam("uid") String uid, @RequestParam("appNames") String appNames) {
        DataSourceUtil.setDataSourceByAppName(null, true);
        DataSourceUtil.setDataSourceByUserId(uid);
        List<String> appNameList = null;
        if(StringUtils.isNotBlank(appNames)){
            appNameList = Arrays.asList(appNames.split(","));
        }
        return userService.getExactFirstLoginRecord(uid, appNameList);
    }
}
