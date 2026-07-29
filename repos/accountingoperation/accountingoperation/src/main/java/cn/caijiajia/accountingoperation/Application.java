package cn.caijiajia.accountingoperation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * created by likun on 2018/12/10
 */
@SpringBootApplication(exclude = {org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration.class})
@EnableDiscoveryClient
@ComponentScan({"cn.caijiajia", "cn.sunline"})
@ImportResource({"${spring.config.name}","classpath:applicationContext-loan-proxy.xml"})
@EnableTransactionManagement(proxyTargetClass = true)
@EnableFeignClients(basePackages = {"cn.caijiajia","cn.sunline"})
@Slf4j
public class Application {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
        log.info("accountingoperation-服务启动成功");
    }
}
