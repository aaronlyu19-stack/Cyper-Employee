package cn.caijiajia.xd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"cn.caijiajia"},
        exclude = {
                DataSourceAutoConfiguration.class,
                RabbitAutoConfiguration.class
        })
@EnableTransactionManagement(proxyTargetClass = true)
public class XdApplicationTest {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(XdApplicationTest.class);
        application.run(args);
    }

}
