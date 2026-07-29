package cn.caijiajia.hbloandeal.aspect.handler;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * Created by Terry on 2019/10/28.
 */
@Slf4j
public class BaseBizAopHandler {
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    public void beforeProceed(Object[] args) {
        // Override in sub class
    }

    public void afterProceeded(Object[] args, Object result, CjjException exception) {
        // Override in sub class
    }

    protected final void produceMessage(String exchange, Object message) {
        log.info("before produce message to exchange: " + exchange, message);
        rabbitTemplate.convertAndSend(exchange, null, message);
        log.info("after produced message to exchange: " + exchange, message);
    }
}
