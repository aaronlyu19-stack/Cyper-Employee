package cn.caijiajia.customercenter.migration.consumer;

import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.datasyn.IncrementDataSynService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 功能描述：
 *
 * @author 刘豪
 * @date 2024/7/4 17:45
 */
@Component
@Slf4j
public class MigrationCustomerConsumer {

    @Resource
    private IncrementDataSynService incrementDataSynService;

    @Resource
    private MigrationConfigs configs;

    /**
     * 接受personas数据变更消息，用于同步增量数据
     */
    public void receivePersonasInfoMsg(@Payload JSONObject msg) {
        String tableName = msg.getString("tableName");
        // 包含tableName，并且等于1是关闭状态，就不保存数据了
        if (configs.getPersonasIncrementMsg().containsKey(tableName) && configs.getPersonasIncrementMsg().get(tableName) == 1) {
            return;
        }

        // INSERT、UPDATE、DELETE、DELETE/INSERT
        String operation = msg.getString("operation");
        // 数据唯一建，id/uid这些
        String dataPkType = msg.getString("dataPkType");
        String dataPk = msg.getString("dataPk");
        boolean isSuccess = incrementDataSynService.insertIncrementTask(tableName, dataPkType, dataPk, operation, TaskSourceEnum.MQ_INCREMENT.name());
        if (!isSuccess) {
            log.warn("保存增量消息同步异常:{}", msg.toJSONString());
            // todo 插入失败，记录日志
        }

    }
}
