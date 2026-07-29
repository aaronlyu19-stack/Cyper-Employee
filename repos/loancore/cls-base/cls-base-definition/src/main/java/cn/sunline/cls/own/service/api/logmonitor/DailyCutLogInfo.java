package cn.sunline.cls.own.service.api.logmonitor;

import lombok.Getter;
import lombok.Setter;


/**
 * <pre>
 * 日切相关日志监控
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/8/16
 */
@Getter
@Setter
public class DailyCutLogInfo extends LogMonitorBaseBo {
    /**
     * 任务ID
     */
    private String jobId;
    /**
     * 任务状态
     */
    private String jobStatus;
    /**
     * 任务完成时间
     */
    private String completedTime;
    /**
     * 任务未完成笔数
     */
    private Long unCompletedNums;
}
