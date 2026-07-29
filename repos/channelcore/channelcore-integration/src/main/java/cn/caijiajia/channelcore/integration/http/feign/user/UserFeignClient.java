/*
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.integration.http.feign.user;

import cn.caijiajia.user.common.req.MobileNextReq;
import cn.caijiajia.user.common.req.SetLoginPwdWithOTPReq;
import cn.caijiajia.user.common.req.VcodeReq;
import cn.caijiajia.user.common.resp.GetAppChannelResp;
import cn.caijiajia.user.common.resp.MobileNextResp;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.common.resp.VcodeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@FeignClient(name="user", path="/user")
public interface UserFeignClient {

    /*返回user表status为null用户*/
    @RequestMapping(value = "/getUserInfoByMobile", method = RequestMethod.GET)
    UserVo getUserInfoByMobile(@RequestParam("mobile") String mobile);

    /*返回user表不区分status的用户*/
    @RequestMapping(value = "/getUserInfoByMobileWithAllStatus", method = RequestMethod.GET)
    UserVo getUserInfoByMobileWithAllStatus(@RequestParam("mobile") String mobile);

    @RequestMapping(value = "/setLoginPwdWithOTP", method = RequestMethod.POST)
    UserVo setLoginPwdWithOTP(@Valid @RequestBody SetLoginPwdWithOTPReq req);

    @RequestMapping(value = "/mobileNext", method = RequestMethod.POST)
    MobileNextResp mobileNext(@Valid @RequestBody MobileNextReq req);

//    @RequestMapping(value = "/login", method = RequestMethod.POST)
//    UserVo userOperLogin(@Valid @RequestBody LoginReq loginReq);

    @RequestMapping(value = "/appChannel", method = RequestMethod.GET)
    GetAppChannelResp getAppChannel(@RequestParam("uid") String uid, @RequestParam("appName") String appName);

    @RequestMapping(value = "/vcode/{type}", method = RequestMethod.POST)
    VcodeResp getVcode(@RequestBody VcodeReq req, @PathVariable("type") String type);

    @RequestMapping(value = "/getUserInfo", method = RequestMethod.GET)
    UserVo getUserInfo(@RequestParam("uid") String uid);

    @RequestMapping(value = "/openLogin/{mobile}", method = RequestMethod.POST)
    UserVo openLogin(@PathVariable("mobile") String mobile);


}
