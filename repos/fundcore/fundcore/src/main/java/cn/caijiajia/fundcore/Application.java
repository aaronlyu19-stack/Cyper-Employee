package cn.caijiajia.fundcore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * fundcore入口类
 *
 * @Author wangjingyuan
 * @Date 2019-04-17 11:01
 * @Version 1.0
 **/
@SpringBootApplication(exclude = {org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration.class})
@EnableDiscoveryClient
@EnableAsync
@ComponentScan({"cn.caijiajia","cn.sunline"})
@ImportResource({"classpath:applicationContext.xml","classpath:applicationContext-loan-proxy.xml"})
public class Application {

    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(Application.class);
        springApplication.run(args);
    }
}
