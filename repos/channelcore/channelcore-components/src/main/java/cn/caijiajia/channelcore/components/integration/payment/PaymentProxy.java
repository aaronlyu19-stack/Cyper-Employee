/*
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2019 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.channelcore.components.integration.payment;


import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 用户中心代理类
 */
@Service
@Slf4j
public class PaymentProxy {

    @Autowired
    private UserFeignClient userFeignClient;

    /**
     * 根据手机号开户
     * @param mobile 手机号
     * @return 用户信息
     */
    public UserVo openLogin(String mobile) {
        return userFeignClient.openLogin(mobile);
    }

    /**
     * 绑卡
     * @param cardInfoBo 卡信息
     */
    public void bindCard(UserCardInfoBo cardInfoBo) {
        // todo
        cardInfoBo.setCardId(UUID.randomUUID().toString());
    }
}
