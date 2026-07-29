package cn.caijiajia.channelcoreapi.constants.creditcore;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * channelgw 状态枚举类
 *
 * @author liuchenglong
 * @date 2025-02-26 19:17
 */
@Getter
@AllArgsConstructor
public enum ChannelGwStatus {

    /**
     * 成功
     */
    SUCCESS("成功"),
    /**
     * 失败
     */
    FAIL("失败"),
    /**
     * 处理中
     */
    PROCESS("处理中"),
    /**
     * 未知
     */
    UNKNOWN("未知"),
    ;

    /**
     * 描述
     */
    private final String desc;
}
