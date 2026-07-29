package cn.caijiajia.fundcore.bo.log;

import lombok.Data;

/**
 * @author zengxiaojie
 */
@Data
public class LogContent {

    /**
     * 上下文追踪号，通常为 RequestId
     */
    private String requestId;

    /**
     * 日志标识 ID，通常使用 UID
     */
    private String uid;

    /**
     * 日志链路标识 ID，通常使用 tractId
     */
    private String traceId;

    /**
     * 可 JSON 序列化的对象负载
     */
    private Object msg;



}
