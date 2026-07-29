package cn.caijiajia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.ActiveProfiles;

@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan("cn.caijiajia")
@ActiveProfiles("local")
public class ApplicationTest {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ApplicationTest.class);
        application.run(args);
    }

}
