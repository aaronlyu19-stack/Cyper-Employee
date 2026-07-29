package cn.caijiajia;

import cn.caijiajia.framework.autoconfigure.FrameworkAutoConfiguration;
import cn.caijiajia.framework.autoconfigure.ZipkinAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"cn.caijiajia"},
        exclude = {
                DataSourceAutoConfiguration.class,
                RabbitAutoConfiguration.class,
                DataSourceAutoConfiguration.class
        })
@EnableTransactionManagement(proxyTargetClass = true)
public class ApplicationTest {

    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(ApplicationTest.class);
        application.run(args);
    }

}
