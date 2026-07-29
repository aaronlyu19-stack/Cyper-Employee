package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

/**
 * 静默签约配置
 *
 * @version 1.0.0
 * @date 2021/11/24
 */
@Data
public class SilentSignConfig {
    /**
     * 批量签约的事件类型
     */
    private String batchSignEventType;

    /**
     * 事件开始时间，单位：分钟
     */
    private int eventStartTime;

    /**
     * 下次处理时间：单位：天
     */
    private int nextHandleDay;

    /**
     * 期望签约数量
     */
    private int expectedSignCount;

    /**
     * 超时时间间隔，单位：分钟
     */
    private Long eventOverTimeInterval;

    /**
     * 银行名称、银行编码映射配置
     */
    private Map<String, String> bankNameCodeMap;

    /**
     * 判断经营活动引擎任务可以认为结束了
     *
     * @param createdAt 活动引擎生成的最早事件时间
     * @return 是否
     */
    public boolean isFinishedBizPlan(Date createdAt) {
        if (this.eventOverTimeInterval == null) {
            return false;
        }
        long interval = Duration.between(createdAt.toInstant(), Instant.now()).toMinutes();
        return interval >= this.eventOverTimeInterval;
    }
}
