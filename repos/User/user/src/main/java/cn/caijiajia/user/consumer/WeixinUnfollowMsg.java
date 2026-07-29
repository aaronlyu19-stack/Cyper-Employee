/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2018 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * Author: hezhihua
 * Date: 2018/4/4
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeixinUnfollowMsg {
    private String openId;
    private String appId;

    public static boolean validate(WeixinUnfollowMsg msg) {
        if (msg == null || StringUtils.isBlank(msg.getOpenId()) || msg.getAppId() == null) {
            return false;
        }

        return true;
    }
}
