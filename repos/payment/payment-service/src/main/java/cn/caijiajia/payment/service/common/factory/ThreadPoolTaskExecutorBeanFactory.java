package cn.caijiajia.payment.service.common.factory;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池创建
 *
 * @date 2021-09-07 15:16
 */
@Service
public class ThreadPoolTaskExecutorBeanFactory {

    /**
     * 线程池配置参数名称-核心线程数
     */
    private static final String THREAD_POOL_PARAM_NAME_CORE_POOL_SIZE = "corePoolSize";
    /**
     * 线程池配置参数默认值-核心线程数
     */
    private static final Integer THREAD_POOL_PARAM_DEFAULT_VALUE_CORE_POOL_SIZE = 20;

    /**
     * 线程池配置参数名称-最大线程数
     */
    private static final String THREAD_POOL_PARAM_NAME_MAX_POOL_SIZE = "maxPoolSize";
    /**
     * 线程池配置参数默认值-最大线程数
     */
    private static final Integer THREAD_POOL_PARAM_DEFAULT_VALUE_MAX_POOL_SIZE = 200;

    /**
     * 线程池配置参数名称-等待队列
     */
    private static final String THREAD_POOL_PARAM_NAME_QUEUE_CAPACITY = "queueCapacity";
    /**
     * 线程池配置参数默认值-等待队列大小
     */
    private static final Integer THREAD_POOL_PARAM_DEFAULT_VALUE_QUEUE_CAPACITY = 2000;

    /**
     * 线程池配置参数名称-线程空闲时间
     */
    private static final String THREAD_POOL_PARAM_NAME_KEEP_ALIVE_SECONDS = "keepAliveSeconds";
    private static final Integer THREAD_POOL_PARAM_DEFAULT_VALUE_KEEP_ALIVE_SECONDS = 300;

    /**
     * UserPay业务流线程池 bean 名称
     */
    public static final String THREAD_POOL_EXECUTOR_BEAN_USER_PAY = "userPayBizFlowThreadPoolExecutor";

    @Autowired
    private PaymentConfigs paymentConfigs;

    /**
     * 代收流程线程池
     *
     * @return
     */
    @Bean(name = THREAD_POOL_EXECUTOR_BEAN_USER_PAY)
    public ThreadPoolTaskExecutor createUserPayBizFlowThreadPoolExecutor() {
        ThreadPoolTaskExecutor userPayBFThreadPoolTaskExecutor = new ThreadPoolTaskExecutor();

        userPayBFThreadPoolTaskExecutor.setCorePoolSize(getThreadPoolConfigParamsValue(THREAD_POOL_EXECUTOR_BEAN_USER_PAY, THREAD_POOL_PARAM_NAME_CORE_POOL_SIZE));
        userPayBFThreadPoolTaskExecutor.setMaxPoolSize(getThreadPoolConfigParamsValue(THREAD_POOL_EXECUTOR_BEAN_USER_PAY, THREAD_POOL_PARAM_NAME_MAX_POOL_SIZE));
        userPayBFThreadPoolTaskExecutor.setQueueCapacity(getThreadPoolConfigParamsValue(THREAD_POOL_EXECUTOR_BEAN_USER_PAY, THREAD_POOL_PARAM_NAME_QUEUE_CAPACITY));
        userPayBFThreadPoolTaskExecutor.setKeepAliveSeconds(getThreadPoolConfigParamsValue(THREAD_POOL_EXECUTOR_BEAN_USER_PAY, THREAD_POOL_PARAM_NAME_KEEP_ALIVE_SECONDS));

        return userPayBFThreadPoolTaskExecutor;
    }

    /**
     * 代收新流程线程池
     *
     * @return
     */
    @Bean(name = "userPayExecutor")
    public ThreadPoolTaskExecutor createUserPayThreadPoolExecutor() {
        // 代收线程参数配置
        UserPayConfigV2.ThreadPoolConfig threadPoolConfig = paymentConfigs.getUserPayConfigV2().getThreadPoolConfig();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(threadPoolConfig.getCorePoolSize());
        executor.setMaxPoolSize(threadPoolConfig.getMaxPoolSize());
        executor.setQueueCapacity(threadPoolConfig.getQueueCapacity());
        executor.setKeepAliveSeconds(threadPoolConfig.getKeepAliveSeconds());
        return executor;
    }

    /**
     * 代收新流程代收结束后待异步处理任务线程池
     *
     * @return
     */
    @Bean(name = "userPayAsyncTaskExecutor")
    public ThreadPoolTaskExecutor createUserPayAsyncTaskExecutor() {
        // 代收线程参数配置
        UserPayAsyncTaskConfig.ThreadPoolConfig threadPoolConfig = paymentConfigs.getUserPayAsyncTaskConfig().getThreadPoolConfig();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(threadPoolConfig.getCorePoolSize());
        executor.setMaxPoolSize(threadPoolConfig.getMaxPoolSize());
        executor.setQueueCapacity(threadPoolConfig.getQueueCapacity());
        executor.setKeepAliveSeconds(threadPoolConfig.getKeepAliveSeconds());
        return executor;
    }

    /**
     * 代付新流程线程池
     *
     * @return
     */
    @Bean(name = "merchPayExecutor")
    public ThreadPoolTaskExecutor createMerchPayThreadPoolExecutor() {
        // 代收线程参数配置
        MerchPayConfigV2.ThreadPoolConfig threadPoolConfig = paymentConfigs.getMerchPayConfigV2().getThreadPoolConfig();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(threadPoolConfig.getCorePoolSize());
        executor.setMaxPoolSize(threadPoolConfig.getMaxPoolSize());
        executor.setQueueCapacity(threadPoolConfig.getQueueCapacity());
        executor.setKeepAliveSeconds(threadPoolConfig.getKeepAliveSeconds());
        return executor;
    }

    /**
     * 协议迁移空读业务线程池
     *
     * @return 线程池
     */
    @Bean(name = "emptyReadExecutor")
    public ThreadPoolTaskExecutor createEmptyReadThreadPoolExecutor() {
        EmptyReadConfig threadPoolConfig = paymentConfigs.getEmptyReadConfig();
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(threadPoolConfig.getCorePoolSize());
        executor.setMaxPoolSize(threadPoolConfig.getMaxPoolSize());
        executor.setQueueCapacity(threadPoolConfig.getQueueCapacity());
        executor.setKeepAliveSeconds(threadPoolConfig.getKeepAliveSeconds());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardPolicy());
        return executor;
    }

    /**
     * 获取线程池配置参数
     *
     * @param threadPoolBeanName
     * @param paramName
     * @return
     */
    private Integer getThreadPoolConfigParamsValue(String threadPoolBeanName, String paramName) {

        ThreadPoolParamConfig threadPoolParamConfig = paymentConfigs.getThreadPoolParamConfigMap().get(threadPoolBeanName);

        switch (paramName) {
            case THREAD_POOL_PARAM_NAME_CORE_POOL_SIZE:
                if (threadPoolParamConfig == null) {
                    return THREAD_POOL_PARAM_DEFAULT_VALUE_CORE_POOL_SIZE;
                }
                return threadPoolParamConfig.getCorePoolSize();

            case THREAD_POOL_PARAM_NAME_MAX_POOL_SIZE:
                if (threadPoolParamConfig == null) {
                    return THREAD_POOL_PARAM_DEFAULT_VALUE_MAX_POOL_SIZE;
                }
                return threadPoolParamConfig.getMaxPoolSize();

            case THREAD_POOL_PARAM_NAME_QUEUE_CAPACITY:
                if (threadPoolParamConfig == null) {
                    return THREAD_POOL_PARAM_DEFAULT_VALUE_QUEUE_CAPACITY;
                }
                return threadPoolParamConfig.getMaxPoolSize();

            case THREAD_POOL_PARAM_NAME_KEEP_ALIVE_SECONDS:
                if (threadPoolParamConfig == null) {
                    return THREAD_POOL_PARAM_DEFAULT_VALUE_KEEP_ALIVE_SECONDS;
                }
                return threadPoolParamConfig.getKeepAliveSeconds();
            default:
                throw new IllegalArgumentException("线程池参数名称错误");
        }

    }

}
