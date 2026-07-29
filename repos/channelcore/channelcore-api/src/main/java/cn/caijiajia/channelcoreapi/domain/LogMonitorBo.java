package cn.caijiajia.channelcoreapi.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <pre>
 * log monitor 打印日志对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Getter
@Setter
@Accessors(chain = true)
public class LogMonitorBo {

    /**
     * 调用方
     */
    private String caller;
    /**
     * 请求流水号
     */
    private String requestId;
    /**
     * 业务场景key
     */
    private String bizKey;
    /**
     * 描述
     */
    private String desc;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 方法名
     */
    private String method;
    /**
     * 异常类型
     */
    private String error;
    /**
     * 耗时
     */
    private Long cost;
    /**
     * 请求
     */
    private String requestBody;
    /**
     * 响应
     */
    private String responseBody;
}
