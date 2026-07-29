package cn.sunline.cls.own.service.api.logmonitor;

import lombok.*;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/01/11 17:03
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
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
