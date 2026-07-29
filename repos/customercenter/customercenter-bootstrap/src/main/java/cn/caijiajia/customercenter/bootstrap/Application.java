package cn.caijiajia.customercenter.bootstrap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;

/**
 * 客户中心启动入口
 *
 * @author 林选伟
 * @date 2024-04-15
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan({"cn.caijiajia", "cn.sunline"})
@EnableFeignClients(basePackages = {"cn.caijiajia"})
@ImportResource({"classpath:applicationContext.xml", "classpath:applicationContext-loan-proxy.xml"})
@Slf4j
public class Application {
    public static void main(String[] args) {
        try {
            SpringApplication application = new SpringApplication(Application.class);
            application.run(args);
        } catch (Exception e) {
            log.error("启动异常：{}", e.getMessage());
            e.printStackTrace();
        }
    }

}
