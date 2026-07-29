package cn.caijiajia.accountingoperation.configuration;

import cn.caijiajia.loanutil.pipeline.PipelineMapper;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

/**
 * date 2019/6/27
 * time 下午8:15
 *
 * @author lilongsheng
 */

@Configuration
public class WebConfig {

    @Bean(name = "pipelineMapper")
    public PipelineMapper pipelineMapper(@Qualifier("transactionManager0") DataSourceTransactionManager transactionManager) throws ClassNotFoundException {
        PipelineMapper pipelineMapper = new PipelineMapper("cn.caijiajia.accountingoperation.mapper.PipelineTaskInfoMapper","cn.caijiajia.accountingoperation.mapper.PipelineProcessInfoMapper",transactionManager);
        return pipelineMapper;
    }

    @Bean(name = "pipelineTaskFactory")
    public PipelineTaskFactory pipelineTaskFactory(@Qualifier("transactionManager0")DataSourceTransactionManager transactionManager) throws ClassNotFoundException {
        return new PipelineTaskFactory(pipelineMapper(transactionManager));
    }
}