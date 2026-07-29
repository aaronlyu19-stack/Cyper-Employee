package cn.caijiajia.hbloandeal.producer;

import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v3.KafkaConfigBo;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.kafka.api.MQProducer;
import cn.caijiajia.kafka.api.Msg;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Charsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Component
public class KafkaLendCostProducer {

    @Autowired
    private MQProducer producer;

    @Autowired
    private LendUpgradeConfigs configs;

    private AtomicLong num = new AtomicLong(1);

    public void sendAsync(String msgInfo) {
        // 异常场景下，提供一键关闭
        if (0 == configs.getLendCostKafkaGrayConfig()){
            return;
        }
        try {
            // 获取配置信息
            KafkaConfigBo kafkaConfig = configs.getLendCostKafkaInfoConfig();
            String topic = kafkaConfig.getTopic();
            String clusterName = kafkaConfig.getClusterName();

            // 判空处理
            if (StringUtil.isNullOrEmpty(msgInfo)) {
                log.info("sendMQ msgInfo is null");
                return;
            }

            byte[] body = (msgInfo + num.incrementAndGet()).getBytes(Charsets.UTF_8);
            Msg msg = Msg.builder().topic(topic).value(body).build();
            // 本地起异步处理，避免阻塞：kafka在获取topic信息时，遇到异常会阻塞
            CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
            CompletableFuture.runAsync(() -> {
                commonReqParams.applyToCurrentThread();
                producer.sendAsync(clusterName, msg, resp -> {
                    // 处理消息发送成功
                    log.info("sendMQ {}.", JSON.toJSONString(resp));
                }, ex -> {
                    // 处理消息发送失败
                    log.error("sendMQ Error.", ex);
                });
            });


        }catch (Exception e){
            log.warn("kafka send error: msg-{}", msgInfo);
        }
    }
}
