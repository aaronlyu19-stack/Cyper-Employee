package cn.caijiajia.customercenter.migration.consumer;

import cn.caijiajia.customercenter.migration.bo.KafkaInitConfBo;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.kafka.api.MQProducer;
import cn.caijiajia.kafka.api.Msg;
import org.apache.commons.codec.Charsets;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 增量数据binlog消息发出模拟测试
 *
 * @author 黄昊
 * @date 2024/7/8 2:20 PM
 */
@Service
public class TestIncrementDataBinLogKafkaMsgProducer {

    @Resource
    private MigrationConfigs migrationConfigs;

    @Autowired
    private MQProducer producer;

    public void sendMsg(String msgInfo) {
        KafkaInitConfBo kafkaInitConfBo = migrationConfigs.getKafkaInitConfBo();
        String topic = kafkaInitConfBo.getTopic();
        String clusterName = kafkaInitConfBo.getClusterName();
        byte[] body = msgInfo.getBytes(Charsets.UTF_8);
        Msg msg = Msg.builder().topic(topic).value(body).build();
        producer.send(clusterName, msg, 10000);
    }

}
