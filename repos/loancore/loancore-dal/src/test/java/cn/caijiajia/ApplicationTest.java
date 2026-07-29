package cn.caijiajia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"cn.caijiajia"},
        exclude = {
                DataSourceAutoConfiguration.class,
                RabbitAutoConfiguration.class
        })
@EnableTransactionManagement(proxyTargetClass = true)
@PropertySource({"classpath:application.properties", "classpath:context-sharding.properties"})
public class ApplicationTest {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ApplicationTest.class);
        application.run(args);
    }

}
