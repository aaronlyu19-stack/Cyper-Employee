package cn.caijiajia.repayengine.util.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogPackage {
    /**
     * 上下文追踪号，通常为 RequestId
     */
    private String traceNo;

    /**
     * 日志标识 ID，通常使用 UID
     */
    private String id;

    /**
     * 可 JSON 序列化的对象负载
     */
    private Object msg;
}
