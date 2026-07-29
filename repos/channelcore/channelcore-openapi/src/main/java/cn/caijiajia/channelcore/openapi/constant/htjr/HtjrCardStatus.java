package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 卡状态
 * @author wuxiaoxing
 * @date 2023/7/27 14:45
 */
@Getter
@AllArgsConstructor
public enum HtjrCardStatus {
    NORMAL("可用"),
    INVALID("失效");

    private final String desc;


}

