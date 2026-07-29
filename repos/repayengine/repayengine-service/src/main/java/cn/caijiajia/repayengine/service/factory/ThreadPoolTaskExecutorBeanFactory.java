package cn.caijiajia.repayengine.service.factory;

import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.bo.ThreadPoolConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池 Bean 工厂，创建业务流和归档查询等异步任务执行器。
 *
 * @date：2019-08-06 10:31
 * @author：lujie
 */
@Service
public class ThreadPoolTaskExecutorBeanFactory {

    @Autowired
    private Configs configs;

    //TODO 参数化改造
    @Bean(name = "bizflowThreadPoolExecutor")
    public ThreadPoolTaskExecutor createBizflowThreadPoolExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }

    @Bean(name = "repayNotifyParentProcessExecutor")
    public ThreadPoolTaskExecutor createRepayNotifyParentProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }

    @Bean(name = "repayApplyProcessExecutor")
    public ThreadPoolTaskExecutor createRepayApplyProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }

    @Bean(name = "deductBillQueryExecutor")
    public ThreadPoolTaskExecutor createDeductBillQueryExecutor() {
//        ThreadPoolConfig threadPoolConfig = configs.getThreadPoolConfig();
//        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
//        executor.setCorePoolSize(threadPoolConfig.getCorePoolSize());
//        executor.setMaxPoolSize(threadPoolConfig.getMaxPoolSize());
//        executor.setQueueCapacity(threadPoolConfig.getQueueCapacity());
//        executor.setKeepAliveSeconds(threadPoolConfig.getKeepAliveSeconds());
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }

    /**
     * 创建 REQ-34526 临时双读验证线程池。
     * 该线程池只承载 DataManage 旧链路返回后的异步新冷存查询，不参与主接口同步返回链路；
     * 后续双读验证下线时需要连同 DataManageDualReadVerifyService 一起删除。
     *
     * @return 双读验证异步任务线程池
     */
    @Bean(name = "dualReadVerifyExecutor")
    public ThreadPoolTaskExecutor createDualReadVerifyExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(300);
        executor.setThreadNamePrefix("dualReadVerify-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }

    @Bean(name = "repayBatchIncomeProcessExecutor")
    public ThreadPoolTaskExecutor createRepayBatchIncomeProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }

    @Bean(name = "lightAssetSyncProcessExecutor")
    public ThreadPoolTaskExecutor createLightAssetSyncProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(20);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }


    @Bean(name = "heavyAssetSyncExecutor")
    public ThreadPoolTaskExecutor createHeavyAssetSyncProcessExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(30);
        executor.setMaxPoolSize(200);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(300);
        return executor;
    }

    @Bean(name = "archiveQueryExecutor")
    public ThreadPoolTaskExecutor createArchiveQueryExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(50);
        executor.setQueueCapacity(200);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("archive-query-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        return executor;
    }
}
