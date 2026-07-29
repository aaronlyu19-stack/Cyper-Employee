package cn.caijiajia.payment.common.configuration.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 线程池配置
 * @author yude
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmptyReadConfig {

    /**
     * 核心线程池数量
     */
    private int corePoolSize = 10;

    /**
     * 最大线程池数量
     */
    private int maxPoolSize = 10;

    /**
     * 线程空闲时间
     */
    private int keepAliveSeconds = 300;

    /**
     * 任务队列容量
     */
    private int queueCapacity = 1000;
}
