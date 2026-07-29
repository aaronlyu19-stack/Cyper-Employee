package cn.caijiajia.loancore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.batch.BatchAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"cn.caijiajia"},
        exclude = {
                DataSourceAutoConfiguration.class,
                RabbitAutoConfiguration.class,
                BatchAutoConfiguration.class
        })
@EnableTransactionManagement(proxyTargetClass = true)
@PropertySource({"classpath:application.properties", "classpath:${context-sharding-properties}", "classpath:${processor.config:config-processor.properties}", "classpath:config-product.properties"})
public class LoancoreApiApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(LoancoreApiApplication.class);
        application.run(args);
    }

}
