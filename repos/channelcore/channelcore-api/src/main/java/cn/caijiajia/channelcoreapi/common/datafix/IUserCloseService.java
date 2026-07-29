package cn.caijiajia.channelcoreapi.common.datafix;

import cn.caijiajia.channelcoreapi.common.datafix.bo.UserCloseFixBO;

/**
 * <p>
 * Copyright (C) 2025/11/14 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/14 9:44
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 文档主要内容及变更信息说明
 * @datetime 2025/11/13 9:44
 **/
public interface IUserCloseService {
    /**
     * 获取业务标识
     * @return 业务标识
     */
    String getBizKey();
    /**
     * 业务处理
     * @param userCloseFixBO 业务参数
     */
    void doClose(UserCloseFixBO userCloseFixBO);
}
