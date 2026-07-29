package cn.caijiajia.lendengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

@SpringBootApplication(exclude = {JpaRepositoriesAutoConfiguration.class})
@EnableDiscoveryClient
@ComponentScan(basePackages = {"cn.caijiajia", "cn.sunline"})
@EnableFeignClients(basePackages = {"cn.caijiajia", "cn.sunline"})
@ImportResource({"classpath:applicationContext.xml", "classpath:applicationContext-loan-proxy.xml"})
public class Application {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(Application.class);
        application.run(args);
    }

}
