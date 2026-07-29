package cn.caijiajia.customercenter.migration.registory;

import cn.caijiajia.customercenter.migration.enums.ExecuteStatusEnum;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.mapper.IncrementDataSynTaskMapper;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import com.google.common.collect.ImmutableSet;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 增量数据同步数据库操作类
 *
 * @author 黄士民
 * @date 2024/6/28 16:20
 */
@Repository
public class IncrementDataSynTaskRepo extends BaseRepository<IncrementDataSynTask, IncrementDataSynTaskMapper> {

    private final Set<String> propertiesSet = ImmutableSet.of("id", "dataTable",
            "dataPk", "dataPkType", "dataOperationType", "taskSource", "createdAt", "retryTimes");

    /**
     * 根据任务来源和分片信息获取初始化任务
     *
     * @param dataType       数据类型
     * @param taskSourceEnum 任务来源
     * @param shardIndex     分片ID
     * @param shardTotal     分片总数
     * @return  增量任务
     */
    public List<IncrementDataSynTask> getInitTasksByShard(String dataType,
                                                          TaskSourceEnum taskSourceEnum,
                                                          int shardIndex,
                                                          int shardTotal,
                                                          int dataNumber,
                                                          boolean orderByCreatedAt) {
        Condition<IncrementDataSynTask> condition = new Condition<>(IncrementDataSynTask.class);
        if (taskSourceEnum != null) {
            condition.and().andEqual(IncrementDataSynTask::getTaskSource, taskSourceEnum.name());
        }
        condition.and().andIn(IncrementDataSynTask::getExecuteStatus, Arrays.asList(ExecuteStatusEnum.INIT.name(), ExecuteStatusEnum.FAILED.name()));
        condition.and().andLessThan(IncrementDataSynTask::getRetryTimes, 4);
        // 如果有带入数据类型，加入查询条件
        Optional.ofNullable(dataType).ifPresent(table -> condition.and().andEqual(IncrementDataSynTask::getDataType, dataType));
        Hints<IncrementDataSynTask> hints = new Hints<>();
        if (orderByCreatedAt) {
            hints.addSort(IncrementDataSynTask::getCreatedAt, Direction.ASC);
        }
        hints.limit(dataNumber);
        hints.setSelectPropertyNames(propertiesSet);
        List<IncrementDataSynTask> synTasks = findColumnByCondition(condition, hints);
        return synTasks.stream().filter(synTask -> synTask.getId() % shardTotal == shardIndex)
                .peek(t -> t.setDataType(dataType)).collect(Collectors.toList());
    }

    /**
     * 根据任务来源和分片信息获取初始化任务
     *
     * @param dataType       数据类型
     * @param taskSourceEnum 任务来源
     * @return  增量任务
     */
    public List<IncrementDataSynTask> fetchToCompare(String dataType,
                                                     TaskSourceEnum taskSourceEnum,
                                                     int dataNumber,
                                                     Long minId) {
        Condition<IncrementDataSynTask> condition = new Condition<>(IncrementDataSynTask.class);
        condition.and().andEqual(IncrementDataSynTask::getTaskSource, taskSourceEnum.name());
        // 待比对数据
        condition.and().andEqual(IncrementDataSynTask::getCompareStatus, 0);
        // 如果有带入数据类型，加入查询条件
        Optional.ofNullable(dataType).ifPresent(table -> condition.and().andEqual(IncrementDataSynTask::getDataType, dataType));
        Hints<IncrementDataSynTask> hints = new Hints<>();
        if (minId != null && minId > 0) {
            condition.and().andGreaterThanEqual(IncrementDataSynTask::getId, minId);
        }
        hints.limit(dataNumber);
        hints.setSelectPropertyNames(propertiesSet);
        hints.addSort(IncrementDataSynTask::getId, Direction.ASC);
        List<IncrementDataSynTask> tasks = findColumnByCondition(condition, hints);
        return tasks.stream().peek(t -> t.setDataType(dataType)).collect(Collectors.toList());
    }

    /**
     * 修改任务状态为处理中
     *
     * @param tasks     任务列表
     * @param execStatus        需要修改的状态
     */
    public void updateExecStatus(List<IncrementDataSynTask> tasks, String execStatus) {
        IncrementDataSynTask updateTask = new IncrementDataSynTask();
        Optional.ofNullable(execStatus).ifPresent(updateTask::setExecuteStatus);
        updateTask.setUpdatedAt(new Date());
        List<Long> idList = tasks.stream().map(IncrementDataSynTask::getId).collect(Collectors.toList());
        Condition<IncrementDataSynTask> condition = new Condition<>(IncrementDataSynTask.class);
        condition.and().andIn(IncrementDataSynTask::getId, idList);
        update(updateTask, condition);
    }

    /**
     * 修改任务比对状态
     *
     * @param tasks     任务列表
     * @param compareStatus        需要修改的状态
     */
    public void updateCompareStatus(List<IncrementDataSynTask> tasks, byte compareStatus) {
        IncrementDataSynTask updateTask = new IncrementDataSynTask();
        Optional.ofNullable(compareStatus).ifPresent(updateTask::setCompareStatus);
        updateTask.setUpdatedAt(new Date());
        List<Long> idList = tasks.stream().map(IncrementDataSynTask::getId).collect(Collectors.toList());
        Condition<IncrementDataSynTask> condition = new Condition<>(IncrementDataSynTask.class);
        condition.and().andIn(IncrementDataSynTask::getId, idList);
        update(updateTask, condition);
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void updateBatchTaskByPrimaryKey(List<IncrementDataSynTask> tasks) {
        tasks.forEach(task -> updateByPrimaryKeyHints(task, new Hints<IncrementDataSynTask>().ignoreNullValue(true)));
    }

    /**
     * 根据id查询需要手动处理的增量任务
     *
     * @param incrementIdList id集合
     * @return
     */
    public List<IncrementDataSynTask> findIncrementTaskByIdList(List<Long> incrementIdList) {
        Condition<IncrementDataSynTask> incrementCondition = createIncrementCondition();
        incrementCondition.and().andIn(IncrementDataSynTask::getId, incrementIdList);
        return findAllByCondition(incrementCondition);
    }

    private Condition<IncrementDataSynTask> createIncrementCondition() {
        return new Condition<>(IncrementDataSynTask.class);
    }
}
