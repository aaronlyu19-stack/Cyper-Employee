package cn.sunline.cls.own.batch.threadpool;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@EnableConfigurationProperties({CommonTaskExecutorProperties.class})
@Configuration
public class CommonExecutorsConfig {

    @Autowired
    private CommonTaskExecutorProperties taskExecutorProperties;


    @Bean(name = "commonTaskExecutor")
    public ThreadPoolTaskExecutor dataphinTaskExecutor() {
        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
        taskExecutor.setCorePoolSize(this.taskExecutorProperties.getCorePoolSize());
        taskExecutor.setMaxPoolSize(this.taskExecutorProperties.getMaxPoolSize());
        taskExecutor.setKeepAliveSeconds(this.taskExecutorProperties.getKeepAliveSeconds());
        taskExecutor.setQueueCapacity(this.taskExecutorProperties.getQueueCapacity());
        taskExecutor.setRejectedExecutionHandler(this.taskExecutorProperties.getRejectedExecutionHandler());
        taskExecutor.setThreadNamePrefix("commonTaskExecutor-");
        return taskExecutor;
    }
    

}
