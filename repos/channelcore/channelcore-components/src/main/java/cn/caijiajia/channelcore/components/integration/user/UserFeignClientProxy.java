/*
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.components.integration.user;
import cn.caijiajia.user.common.req.ChangeMobileReqForXd;
import cn.caijiajia.user.common.req.CloseReqForXd;
import cn.caijiajia.user.common.req.UserRegistryForXdReq;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.feignclient.UserForXdFeignClient;


import cn.caijiajia.user.common.resp.UserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户中心代理类
 */
@Service
@Slf4j
public class UserFeignClientProxy {


    @Autowired
    private UserForXdFeignClient userFeignClientProxy;

    /**
     * 根据手机号开户
     * @param mobile 手机号
     * @return 用户信息
     */
    public UserVo openLogin(String mobile, String uid) {
        UserRegistryForXdReq userRegistryForXdReq = new UserRegistryForXdReq();
        userRegistryForXdReq.setUid(uid);
        userRegistryForXdReq.setMobile(mobile);
        UserRegistryResp userRegistryResp = userFeignClientProxy.userRegistryForXD(userRegistryForXdReq);
        UserVo userVo = new UserVo();
        userVo.setUid(userRegistryResp.getUid());
        userVo.setMobile(userRegistryResp.getMobile());
        return userVo;
    }

    /**
     * 修改手机号
     * @param mobile 手机号
     * @param uid uid
     */
    public void changeMobile(String mobile, String uid) {
        ChangeMobileReqForXd changeMobileReqForXd = new ChangeMobileReqForXd();
        changeMobileReqForXd.setUid(uid);
        changeMobileReqForXd.setNewMobile(mobile);
        userFeignClientProxy.changeMobileForXd(changeMobileReqForXd);
    }

    /**
     * 注销用户
     * @param uid uid
     */
    public void closeUser(String uid) {
        CloseReqForXd closeReqForXd = new CloseReqForXd();
        closeReqForXd.setUid(uid);
        userFeignClientProxy.closeForXd(closeReqForXd);
    }

    /**
     * 根据uid获取用户信息
     * @param uid uid
     * @return resp
     */
    public UserRegistryResp getUserRegistry(String uid) {
        return userFeignClientProxy.getUserRegistry(uid);

    }
}
