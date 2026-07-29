package cn.caijiajia.customercenter.migration.job.datasyn;

import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.enums.ExecuteStatusEnum;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.po.HistoryDataSynTask;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.registory.HistoryDataSynTaskRepo;
import cn.caijiajia.customercenter.migration.registory.IncrementDataSynTaskRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 历史数据同步服务
 *
 * @author 付晓飞
 * @date 2024/6/24 4:31 下午
 */
@Slf4j
@Service
public class HistoryDataSynService {

    @Resource
    private HistoryDataSynTaskRepo historyDataSynTaskRepo;

    @Resource
    private IncrementDataSynTaskRepo incidentDataSynTaskRepo;

    @Resource
    private MigrationConfigs migrationConfigs;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private HistoryDataSynService proxy;


    /**
     * 数据同步任务
     */
    public void dataSyn(DataType dataType, Integer dataNumber) {
        if (dataNumber == null || dataNumber <= 0) {
            MigrationConfigs.DataSynConf dataSynConf = migrationConfigs.getHistoryDataSynConf().get(dataType.name());
            dataNumber = dataSynConf == null ? 200 : dataSynConf.getDataNumber();
        }
        if (dataNumber <= 0) {
            LogUtil.error("数据同步任务失败，未配置数据同步量", "historyDataSyn", dataType.name());
            return;
        }
        Integer finalDataNumber = dataNumber;
        HistoryDataSynTask task = LockUtil.lock(dataType.getLockKey(), () -> buildHistoryDataSynTask(dataType, finalDataNumber));
        if (task == null) {
            LogUtil.warn("数据同步任务不存在，请检查任务是否结束", "historyDataSyn", dataType.name());
            return;
        }
        proxy.dataSyn(task);
    }

    /**
     * 数据同步异常任务重试
     *
     * @param dataType 数据类型
     */
    public void dataSynRetry(DataType dataType) {
        HistoryDataSynTask task = LockUtil.lock(dataType.getLockKey(), () -> queryHistoryDataSynRetryTask(dataType));
        if (task == null) {
            return;
        }
        proxy.dataSyn(task);
    }

    /**
     * 数据同步任务
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public <T extends ISynData> void dataSyn(HistoryDataSynTask synTask) {
        // 1. 参数校验
        LogUtil.info("当前任务执行参数", "historyDataSyn", JSON.toJSONString(synTask));
        try {
            @SuppressWarnings("unchecked")
            IDataSynHandle<T> dataSynHandle = (IDataSynHandle<T>) DataSynHandleFactory.getDataSynHandle(DataType.valueOf(synTask.getDataType()));
            List<T> data = dataSynHandle.fetchData(synTask.getMinId(), synTask.getMaxId());
            if (CollectionUtils.isEmpty(data)) {
                synTask.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
                historyDataSynTaskRepo.updateByPrimaryKey(synTask);
                return;
            }
            List<IncrementDataSynTask> incrementDataSynTasks = new ArrayList<>();
            for (T t : data) {
                try {
                    boolean success = dataSynHandle.synData(t);
                    if (!success) {
                        IncrementDataSynTask task = buildIncrementDataSynTask(synTask, t, null);
                        incrementDataSynTasks.add(task);
                    }
                } catch (Exception e) {
                    LogUtil.warn("单条数据同步任务失败", "historyDataSyn", e, t, synTask.getTaskCode());
                    IncrementDataSynTask task = buildIncrementDataSynTask(synTask, t, e);
                    incrementDataSynTasks.add(task);
                }
            }
            if (!incrementDataSynTasks.isEmpty()) {
                int i = incidentDataSynTaskRepo.saveAllByHints(incrementDataSynTasks, new Hints<IncrementDataSynTask>().ignoreNullValue(true));
                LogUtil.info("数据同步失败任务保存为增量数据同步任务", "historyDataSyn", i, synTask.getTaskCode());
            }
            synTask.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
            historyDataSynTaskRepo.updateByPrimaryKey(synTask);
        } catch (Exception e) {
            LogUtil.error("批次数据同步任务失败", "historyDataSyn", e, synTask.getTaskCode());
            synTask.setExecuteStatus(ExecuteStatusEnum.FAILED.name());
            String message = e.getMessage();
            synTask.setErrorMsg(StringUtils.isNotBlank(message) && message.length() > 200 ? message.substring(0, 200) : message);
            historyDataSynTaskRepo.updateByPrimaryKey(synTask);
        }
    }

    /**
     * 根据历史同步任务和当前数据对象构建增量同步任务。
     * 此方法用于处理历史数据同步任务失败或异常的情况，将任务转换为增量同步任务进行重试。
     *
     * @param synTask 历史数据同步任务对象，提供同步任务的基础信息。
     * @param t       当前需要同步的数据对象，用于获取数据主键等信息。
     * @param e       同步过程中发生的异常，用于判断是跳过同步还是标记为插入。
     * @param <T>     泛型参数，限定为实现IData接口的类，表示可同步的数据类型。
     * @return 返回构建好的增量同步任务对象。
     */
    private <T extends ISynData> IncrementDataSynTask buildIncrementDataSynTask(HistoryDataSynTask synTask, T t, Exception e) {
        IncrementDataSynTask incrementDataSynTask = modelMapper.map(synTask, IncrementDataSynTask.class);
        incrementDataSynTask.setDataOperationType("INSERT");
        incrementDataSynTask.setDataPkType("ID");
        incrementDataSynTask.setDataPk(String.valueOf(t.getId()));
        incrementDataSynTask.setTaskSource(TaskSourceEnum.HISTORY_PROCESS_ERROR.name());
        if (e instanceof IDataSynHandle.SkipSynException) {
            incrementDataSynTask.setExecuteStatus(ExecuteStatusEnum.SKIP.name());
        } else {
            incrementDataSynTask.setExecuteStatus(ExecuteStatusEnum.FAILED.name());
        }
        incrementDataSynTask.setId(null);
        String message = e == null || e.getMessage() == null ? "同步失败" : e.getMessage();
        incrementDataSynTask.setErrorMsg(message.length() > 200 ? message.substring(0, 200) : message);
        return incrementDataSynTask;
    }

    /**
     * 构建历史数据同步任务
     *
     * @param dataType   数据类型
     * @param dataNumber 同步数据量
     * @return 历史数据同步任务
     */
    private HistoryDataSynTask buildHistoryDataSynTask(DataType dataType, Integer dataNumber) {
        Long maxId = historyDataSynTaskRepo.queryMaxIdByDataType(dataType.name());
        if (maxId == null) {
            maxId = 0L;
        }
        Map<String, MigrationConfigs.DataSynConf> dataSynConf = migrationConfigs.getHistoryDataSynConf();
        if (dataSynConf.containsKey(dataType.name()) && maxId + 1 > dataSynConf.get(dataType.name()).getMaxId()) {
            return null;
        }
        HistoryDataSynTask synTask = new HistoryDataSynTask();
        synTask.setDataType(dataType.name());
        synTask.setDataTypeDecs(dataType.getDesc());
        synTask.setDataTable(dataType.getDataTable());
        synTask.setExecuteStatus(ExecuteStatusEnum.PROCESSING.name());
        synTask.setMinId(maxId + 1);
        maxId = maxId + dataNumber;
        if (dataSynConf.containsKey(dataType.name()) && maxId > dataSynConf.get(dataType.name()).getMaxId()) {
            maxId = dataSynConf.get(dataType.name()).getMaxId();
        }
        synTask.setMaxId(maxId);
        synTask.setTaskCode(UUID.randomUUID().toString());
        historyDataSynTaskRepo.save(synTask);
        return synTask;
    }

    /**
     * 查询历史数据待同步任务
     *
     * @param dataType 数据类型
     * @return 待重试任务
     */
    private HistoryDataSynTask queryHistoryDataSynRetryTask(DataType dataType) {
        HistoryDataSynTask task = historyDataSynTaskRepo.queryRetryTask(dataType.name());
        if (task != null) {
            task.setExecuteStatus(ExecuteStatusEnum.PROCESSING.name());
            historyDataSynTaskRepo.updateByPrimaryKey(task);
        }
        return task;
    }

    /**
     * @param taskCodes 需要补偿的任务codes
     */
    public void manualSataSynRetry(List<String> taskCodes) {

        // taskCode查询需要手动补偿的任务
        List<HistoryDataSynTask> tasks = historyDataSynTaskRepo.queryByTaskCodes(taskCodes);
        if (CollectionUtils.isEmpty(tasks)) {
            return;
        }
        // 如果是成功或者处理中，则不处理
        tasks.forEach(task -> {
            boolean canRetry = task != null && !task.getExecuteStatus().equals(ExecuteStatusEnum.SUCCESS.name());
            if (canRetry) {
                task.setExecuteStatus(ExecuteStatusEnum.PROCESSING.name());
                historyDataSynTaskRepo.updateByPrimaryKey(task);
                proxy.dataSyn(task);
            }
        });
    }
}
