package cn.caijiajia.feecalculator;

import cn.caijiajia.bizflow.decision.core.monitor.ExecutorFactsAspect;
import cn.caijiajia.bizflow.decision.core.monitor.NewExecutorFactsAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @desc：SpringBoot 应用主入口
 * @date：2019-06-25 13:52
 * @author：lujie
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, RabbitAutoConfiguration.class})
@ComponentScan(value = {"cn.caijiajia", "cn.sunline.cls"}, excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {ExecutorFactsAspect.class, NewExecutorFactsAspect.class})})
@EnableFeignClients({"cn.caijiajia", "cn.sunline"})
@ImportResource("classpath:applicationContext.xml")
@EnableDiscoveryClient
//@EnableAutoConfiguration(exclude = {org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class})
@EnableAsync
@Slf4j
public class Application {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
    }
}
