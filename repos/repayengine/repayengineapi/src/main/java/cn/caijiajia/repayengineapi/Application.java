package cn.caijiajia.repayengineapi;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

/**
 * 启动类
 * @description: 启动类
 * @author: wuqingwu
 * @create: 2024/09/03 19:57
 */
@SpringBootApplication
@ComponentScan(value = {"cn.caijiajia"})
@EnableFeignClients(basePackages = {"cn.caijiajia"})
@ImportResource({"classpath:applicationContext.xml"})
@EnableDiscoveryClient
@Slf4j
public class Application {

    /**
     *  启动方法
     * @param args 参数
     */
    public static void main(String[] args) {
        log.info("RepayEngineApi starting...");
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
        log.info("RepayEngineApi SpringApplication started:*******************Hello World!*******************");

    }
}
