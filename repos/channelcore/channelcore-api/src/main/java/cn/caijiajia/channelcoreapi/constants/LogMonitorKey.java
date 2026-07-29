package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日志监控枚举
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum LogMonitorKey {

    /**
     * 报文网关调用
     */
    CHANNEL_GW_CALL("channel_gw_call", "报文网关调用"),
    /**
     * 报文网关调用异常
     */
    CHANNEL_GW_CALL_ERROR("channel_gw_call_error", "报文网关调用异常"),
    ;

    /**
     * 日志监控bizKey
     */
    private final String key;
    /**
     * 日志监控desc
     */
    private final String desc;
}
