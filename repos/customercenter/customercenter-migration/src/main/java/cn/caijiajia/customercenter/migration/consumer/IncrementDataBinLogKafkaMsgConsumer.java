package cn.caijiajia.customercenter.migration.consumer;

import cn.caijiajia.customercenter.migration.bo.KafkaInitConfBo;
import cn.caijiajia.customercenter.migration.bo.KafkaMsgDataBo;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.datasyn.IncrementDataSynService;
import cn.caijiajia.kafka.api.MQConsumerFactory;
import cn.caijiajia.kafka.api.Msg;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Map;

/**
 * 增量数据binlog kafka消息消费落表
 *
 * @author 黄昊
 * @date 2024/7/5 5:31 PM
 */
@Component
@Slf4j
public class IncrementDataBinLogKafkaMsgConsumer {

    @Resource
    private MQConsumerFactory factory;

    @Resource
    private MigrationConfigs migrationConfigs;
    @Resource
    private IncrementDataSynService incrementDataSynService;

    @PostConstruct
    public void init() throws Exception {
        log.info("客户中心迁移，增量binlog数据同步开启");
        KafkaInitConfBo kafkaInitConfBo = migrationConfigs.getKafkaInitConfBo();
        factory.buildMQAutoConsumer(kafkaInitConfBo.getClusterName(), kafkaInitConfBo.getTopic(), kafkaInitConfBo.getGroupId(), this::onKafkaMsg);
    }

    /**
     * 增量数据binlog同步落表
     *
     * @param msg 消息数据
     * @return 是否消费成功
     */
    public boolean onKafkaMsg(Msg msg) {
        try {
            log.info("客户中心迁移，增量binlog数据信息：{}", msg.getMsgBodyAsString());
            KafkaMsgDataBo kafkaMsgDataBo = JSON.parseObject(msg.getMsgBodyAsString(), KafkaMsgDataBo.class);
            // 数据校验
            dataCheck(kafkaMsgDataBo);

            Map<String, Integer> dataMigrationKafkaSwitch = migrationConfigs.getDataMigrationKafkaSwitch();
            if (1 == dataMigrationKafkaSwitch.get(kafkaMsgDataBo.getTableName())) {
                // 如果开关打开，则binlog落表
                incrementDataSynService.insertIncrementTask(kafkaMsgDataBo.getTableName(), kafkaMsgDataBo.getDataPkType(), kafkaMsgDataBo.getDataPk(), kafkaMsgDataBo.getOperation(), TaskSourceEnum.BIN_LOG_INCREMENT.name());
            }
        } catch (Exception e) {
            log.error("增量数据落表消费kafka消息消费异常，{}", JSON.toJSONString(msg), e);
            try {
                // 遇错延迟10s，避免暴力刷日志
                Thread.sleep(10000);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
        return true;
    }

    private void dataCheck(KafkaMsgDataBo kafkaMsgDataBo) {
    }
}
