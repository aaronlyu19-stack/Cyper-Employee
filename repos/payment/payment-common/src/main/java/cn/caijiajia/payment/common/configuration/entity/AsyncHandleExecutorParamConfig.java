package cn.caijiajia.payment.common.configuration.entity;

/**
 * 异步还款job执行参数
 *
 * @author GengZhuozhuo
 * @date 2020-08-02
 */
public class AsyncHandleExecutorParamConfig {

    /**
     * 核心线程数 及 工作线程数
     */
    private Integer corePoolSize = 1;

    /**
     * 并行执行的线程数量
     */
    private static final Integer DEFAULT_THREAD_COUNT = 1;

    public int getCorePoolSize() {
        return Math.min(Math.max(this.corePoolSize, DEFAULT_THREAD_COUNT), 100);
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }
}
