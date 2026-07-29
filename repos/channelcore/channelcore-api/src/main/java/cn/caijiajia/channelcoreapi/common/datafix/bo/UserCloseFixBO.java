package cn.caijiajia.channelcoreapi.common.datafix.bo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>
 * Copyright (C) 2025/11/12 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/12 19:52
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 用户注销对象
 * @datetime 2025/11/12 19:52
 **/
@Data
@Accessors(chain = true)
public class UserCloseFixBO {
    /**
     * 桶地址
     */
    private String bucketName;
    /**
     * 文件地址
     */
    private String fileName;
    /**
     * 业务标识
     */
    private String bizKey;
    /**
     * 处理线程数
     */
    private Integer executeThreadNum = 10;
    /**
     * 最大等待任务数
     */
    private Integer maxWaitTaskCount = 500;
}
