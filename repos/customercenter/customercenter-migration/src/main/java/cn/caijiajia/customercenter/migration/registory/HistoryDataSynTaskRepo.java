package cn.caijiajia.customercenter.migration.registory;

import cn.caijiajia.customercenter.migration.enums.ExecuteStatusEnum;
import cn.caijiajia.customercenter.migration.mapper.HistoryDataSynTaskMapper;
import cn.caijiajia.customercenter.migration.po.HistoryDataSynTask;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 历史数据同步任务数据库操作类
 *
 * @author 付晓飞
 * @date 2024/7/3 下午7:37
 */
@Repository
public class HistoryDataSynTaskRepo extends BaseRepository<HistoryDataSynTask, HistoryDataSynTaskMapper> {

    /**
     * 根据数据类型查询最大id
     *
     * @param dataType 数据类型
     * @return 最大id
     */
    public Long queryMaxIdByDataType(String dataType) {
        return baseMapper.queryMaxIdByDataType(dataType);
    }

    /**
     * 查询需要重试的历史数据同步任务。
     * <p>
     * 此方法旨在寻找执行状态为失败且重试次数不超过3次的历史数据同步任务。
     * 通过条件构造器构建查询条件，限定任务的执行状态和重试次数范围。
     * 并按照创建时间升序排序，返回第一个满足条件的任务对象。
     * 如果没有符合条件的任务，则返回null。
     *
     * @param dataType 数据类型标识，用于限定查询的历史数据同步任务的类型。
     * @return 符合条件的历史数据同步任务对象，如果没有则返回null。
     */
    public HistoryDataSynTask queryRetryTask(String dataType) {
        Condition<HistoryDataSynTask> condition = new Condition<>(HistoryDataSynTask.class);
        condition.and().andEqual(HistoryDataSynTask::getExecuteStatus, ExecuteStatusEnum.FAILED.name());
        condition.and().andLessThanEqual(HistoryDataSynTask::getRetryTimes, 3);
        List<HistoryDataSynTask> tasks = baseMapper.findAllByConditionHints(condition, new Hints<HistoryDataSynTask>().addSort(HistoryDataSynTask::getCreatedAt, Direction.ASC).limit(1));
        if (CollectionUtils.isNotEmpty(tasks)) {
            return tasks.get(0);
        }
        return null;
    }

    /**
     * by taskcode查询需要手动补偿的任务
     *
     * @param taskCodes 任务codes
     * @return 任务信息
     */
    public List<HistoryDataSynTask> queryByTaskCodes(List<String> taskCodes) {
        Condition<HistoryDataSynTask> condition = new Condition<>(HistoryDataSynTask.class);
        condition.and().andIn(HistoryDataSynTask::getTaskCode, taskCodes);
        return baseMapper.findAllByCondition(condition);
    }
}
