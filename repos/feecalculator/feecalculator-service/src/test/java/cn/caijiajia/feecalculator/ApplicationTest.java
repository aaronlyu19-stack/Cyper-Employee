package cn.caijiajia.feecalculator;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @Auther: houjun
 * @Date: 2020/5/12 10:17
 * @Description:
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, RabbitAutoConfiguration.class,org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class})
@ComponentScan({"cn.caijiajia", "cn.sunline.cls"})
@EnableFeignClients({"cn.caijiajia", "cn.sunline"})
@ImportResource("classpath:applicationContext-test.xml")
@EnableDiscoveryClient
@EnableAsync
@Slf4j
public class ApplicationTest {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ApplicationTest.class);
        application.run(args);
    }
}
