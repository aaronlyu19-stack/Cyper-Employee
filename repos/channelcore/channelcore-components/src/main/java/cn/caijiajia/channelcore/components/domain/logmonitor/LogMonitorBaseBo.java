package cn.caijiajia.channelcore.components.domain.logmonitor;

import lombok.*;

/**
 * 日志监控对象基类
 *
 * @author wangtaotao
 */
@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LogMonitorBaseBo {

    /**
     * 调用方
     */
    private String caller;

    /**
     * 请求id
     */
    private String requestId;

    /**
     * 指标key
     */
    private String bizKey;

    /**
     * 指标描述
     */
    private String desc;
}
