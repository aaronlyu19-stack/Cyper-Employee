package cn.caijiajia.repayengine;

/**
 * @desc：repayengine 应用启动主入口
 * @date：2019-07-18 16:53
 * @author：lujie
 */

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.ImportResource;


@SpringBootApplication
@ComponentScan(value = {"cn.caijiajia","cn.sunline"})
@EnableFeignClients(basePackages = {"cn.caijiajia","cn.sunline"})
@ImportResource({"classpath:applicationContext-loan-proxy.xml", "classpath:applicationContext-trade-logmonitor.xml"})
@EnableDiscoveryClient
@Slf4j
public class Application {

    public static void main(String[] args) {
        log.info("RepayEngine starting...");
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
        log.info("RepayEngine SpringApplication started:Hello World!");

    }

}