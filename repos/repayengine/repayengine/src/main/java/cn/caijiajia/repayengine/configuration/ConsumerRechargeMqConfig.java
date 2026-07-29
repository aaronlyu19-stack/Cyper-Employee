package cn.caijiajia.repayengine.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

/**
 * @description: 接收消息开关配置,系统配置consumer.mq.recharge = true 时此配置生效
 * @author: wuqingwu
 * @create: 2022/03/01 15:11
 */

@Configuration
@ConditionalOnProperty(prefix = "consumer.mq", name = "recharge", havingValue = "true")
@ImportResource("classpath:application-recharge-mq.xml")
public class ConsumerRechargeMqConfig {
}
