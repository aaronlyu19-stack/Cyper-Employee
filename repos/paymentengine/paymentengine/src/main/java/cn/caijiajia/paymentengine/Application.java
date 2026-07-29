package cn.caijiajia.paymentengine;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan("cn.caijiajia")
@ImportResource("classpath:applicationContext.xml")
@Slf4j
public class Application {

    public static void main(String[] args) {
        log.info("PaymentEngine starting...");
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
        log.info("PaymentEngine SpringApplication started:Hello World!");

    }

}
