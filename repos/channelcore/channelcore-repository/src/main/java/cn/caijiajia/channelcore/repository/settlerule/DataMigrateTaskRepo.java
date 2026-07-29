package cn.caijiajia.channelcore.repository.settlerule;


import cn.caijiajia.channelcore.repository.entity.DataMigrateTask;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import cn.caijiajia.channelcore.repository.mapper.DataMigrateTaskMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 功能描述：数据迁移任务仓储
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class DataMigrateTaskRepo extends BaseRepository<DataMigrateTask, DataMigrateTaskMapper> {


    public List<DataMigrateTask> queryDataMigrateTask(String dataSource, String dbName, String tableName, String status) {
        Condition<DataMigrateTask> condition = new Condition<>(DataMigrateTask.class);
        condition.and().andEqual(DataMigrateTask::getDataSource, dataSource)
                .andEqual(DataMigrateTask::getDbName, dbName)
                .andEqual(DataMigrateTask::getTableName, tableName)
                .andEqual(DataMigrateTask::getHandleStatus, status);
        return findAllByCondition(condition);
    }

    public DataMigrateTask queryDataMigrateTask(String status, String taskType) {
        Condition<DataMigrateTask> condition = new Condition<>(DataMigrateTask.class);
        condition.and().andEqual(DataMigrateTask::getTaskType, taskType)
                .andEqual(DataMigrateTask::getHandleStatus, status);
        Hints<DataMigrateTask> hints = new Hints<DataMigrateTask>().addSort("updated_at", Direction.DESC);
        List<DataMigrateTask> allByConditionHints = findAllByConditionHints(condition, hints);
        return CollectionUtils.isEmpty(allByConditionHints) ? null : allByConditionHints.get(0);
    }


}
