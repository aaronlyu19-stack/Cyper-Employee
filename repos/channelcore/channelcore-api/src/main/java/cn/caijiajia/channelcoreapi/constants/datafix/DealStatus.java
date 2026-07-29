package cn.caijiajia.channelcoreapi.constants.datafix;

import lombok.Getter;

/**
 * <p>
 * Copyright (C) 2025/11/12 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/12 20:05
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 处理结果
 * @datetime 2025/11/12 20:05
 **/
@Getter
public enum DealStatus {
    INIT("初始化"),
    SUCCESS("成功"),
    FAILED("失败");
    private final String desc;
    DealStatus(String desc) {
        this.desc = desc;
    }
}
