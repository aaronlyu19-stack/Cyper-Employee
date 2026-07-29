package cn.caijiajia.lendengine.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 事件配置
 *
 * @author 付晓飞
 * @date 2023/10/24 2:45 下午
 */
@Configuration
public class BizEventConfiguration {

    public static final String LE_BIZ_EVENT_QUEUE = "lendengine.queue.bizEventNewMqGeneralMsg";

    /**
     * lendengine 事件消息 queue
     *
     * @return
     */
    @Bean
    public String bizTriggerMqQueue() {
        return LE_BIZ_EVENT_QUEUE;
    }

}
