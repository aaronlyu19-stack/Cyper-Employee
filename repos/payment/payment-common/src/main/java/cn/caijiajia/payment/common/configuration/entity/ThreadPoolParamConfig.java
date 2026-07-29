package cn.caijiajia.payment.common.configuration.entity;

import lombok.Getter;

/**
 * 线程池参数配置
 *
 * @date 2021-09-07 16:25
 */
@Getter
public class ThreadPoolParamConfig {

    /**
     * 核心线程数
     */
    private Integer corePoolSize = 20;

    /**
     * 最大线程数
     */
    private Integer maxPoolSize = 200;

    /**
     * 阻塞队列大小
     */
    private Integer queueCapacity = 2000;

    /**
     * 线程空闲时间
     */
    private Integer keepAliveSeconds = 300;

    public void setCorePoolSize(Integer corePoolSize) {
        if (corePoolSize <= 0) {
            return;
        }
        this.corePoolSize = corePoolSize;
    }

    public void setMaxPoolSize(Integer maxPoolSize) {
        if (maxPoolSize <= 0) {
            return;
        }
        this.maxPoolSize = maxPoolSize;
    }

    public void setQueueCapacity(Integer queueCapacity) {
        if (queueCapacity <= 0) {
            return;
        }
        this.queueCapacity = queueCapacity;
    }

    public void setKeepAliveSeconds(Integer keepAliveSeconds) {
        if (keepAliveSeconds <= 0) {
            return;
        }
        this.keepAliveSeconds = keepAliveSeconds;
    }
}
