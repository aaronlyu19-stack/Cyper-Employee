package cn.caijiajia.zhx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"cn.caijiajia"},
        exclude = {
                DataSourceAutoConfiguration.class,
                RabbitAutoConfiguration.class
        })
@EnableTransactionManagement(proxyTargetClass = true)
public class ZhxApplicationTest {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ZhxApplicationTest.class);
        application.run(args);
    }

}

