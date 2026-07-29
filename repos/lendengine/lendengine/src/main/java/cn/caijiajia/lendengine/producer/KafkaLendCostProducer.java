package cn.caijiajia.lendengine.producer;

import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KafkaLendCostProducer {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineTrackingProducer trackingProducer;


    /**
     * 发送跟踪消息到Kafka队列
     * <p>
     * 此方法根据业务ID和跟踪消息对象，将消息发送到Kafka队列中
     * 它首先检查是否需要发送消息，然后计算消息的跟踪信息，
     * 并在发送完成后清除相关的跟踪信息
     *
     * @param trackingMessage 跟踪消息对象，包含要发送的消息的信息
     * @param bizId           业务ID，用于标识和跟踪特定的业务操作
     */
    public void send(TrackingMessage trackingMessage, String bizId) {

        try {
            // 异常场景下，提供一键关闭
            if (0 == configs.getLendCostKafkaGrayConfig()) {
                return;
            }
            // 计算跟踪消息，准备发送到Kafka队列
            trackingProducer.calc(trackingMessage);

        } catch (Exception e) {
            // 记录Kafka发送消息时的异常信息
            log.warn("kafka send error: msg-{}", JSON.toJSONString(trackingMessage));
        } finally {
            // 无论消息发送是否成功，都清除与业务ID相关的跟踪信息
            KafkaTrackUtil.clear(bizId);
        }
    }
}
