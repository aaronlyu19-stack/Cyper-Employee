package cn.caijiajia.payment.common.configuration.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 代收流程异步处理流程相关配置
 */
@Setter
@Getter
public class UserPayAsyncTaskConfig {

    /**
     * 线程池相关配置
     */
    private ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();


    /**
     * 线程池相关配置
     */
    @Setter
    @Getter
    public static class ThreadPoolConfig {

        /**
         * 核心线程池数量
         */
        private int corePoolSize = 20;

        /**
         * 最大线程池数量
         */
        private int maxPoolSize = 200;

        /**
         * 线程空闲时间
         */
        private int keepAliveSeconds = 300;

        /**
         * 任务队列容量
         */
        private int queueCapacity = 2000;

    }
}
