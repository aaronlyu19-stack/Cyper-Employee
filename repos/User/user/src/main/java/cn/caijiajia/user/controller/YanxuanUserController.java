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

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.user.common.constant.ErrorCodes;
import cn.caijiajia.user.common.constant.ErrorMsgs;
import cn.caijiajia.user.service.YanxuanUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.net.URISyntaxException;
import java.util.Map;

/**
 * @author Elliott
 *
 */
@RestController
public class YanxuanUserController {

    @Autowired
    private YanxuanUserService yanxuanUserService;

    /**
     * 获取严选 CPS 登录 url
     * @param params
     * @return
     * @throws URISyntaxException
     */
    @RequestMapping(value = "/yanxuanLogin", method = RequestMethod.POST)
    @Deprecated
    public Map<String, String> yanxuanLogin(@RequestBody Map<String, String> params) throws URISyntaxException {
        throw new CjjClientException(ErrorCodes.ERR_OLD_APP_VERSION, ErrorMsgs.ERR_OLD_APP_VERSION);
//		Map<String, String> result = Maps.newHashMap();
//		result.put("redirectUrl", yanxuanUserService.constructYanxuanCpsLoginUrl(params.get("nextUrl")));
//		return result;
    }

}