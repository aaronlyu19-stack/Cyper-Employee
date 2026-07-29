package cn.sunline.cls.own.service.api.logmonitor;

import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 方法执行时间打印日志信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/17
 */
@Getter
@Setter
public class ExecuteTimeLogInfo extends LogMonitorBaseBo {

    /**
     * 执行方法名
     */
    private String executeTimeName;
    /**
     * 总执行时间
     */
    private long totalTimeMillis;

}
