package cn.caijiajia.customercenter.migration.job.datasyn;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.enums.ExecuteStatusEnum;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.registory.IncrementDataSynTaskRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 增量数据同步服务
 *
 * @author 付晓飞
 * @date 2024/7/3 下午4:15
 */
@Slf4j
@Service
public class IncrementDataSynService {

    @Resource
    private MigrationConfigs migrationConfigs;

    @Resource
    private IncrementDataSynTaskRepo incrementDataSynTaskRepo;

    /**
     * 插入增量同步任务。
     *
     * @param tableName  表名，用于获取该表的数据类型。
     * @param dataPkType 数据查询的主键（可以不是数据库的主键）类型，可以是id、uid、cardId等，也可以是自定义的主键类型
     * @param dataPk     数据查询的主键（可以不是数据库的主键），根据不同的主键类型插入的不同的数据；对应自定义的主键类型，可以自定义主键值，查询的时候需要解析
     * @param operation  操作类型，例如插入、更新或删除。
     * @return 如果任务插入成功，则返回true；如果表的数据类型未配置，则返回false。
     */
    public boolean insertIncrementTask(String tableName, String dataPkType, String dataPk, String operation, String taskSource) {
        List<DataType> types;
        if (TaskSourceEnum.BIN_LOG_INCREMENT.name().equals(taskSource)) {
            types = DataType.getDataTypesByTableAllMatch(tableName);
        } else {
            types = DataType.getDataTypesByTable(tableName);
        }

        if (CollectionUtils.isEmpty(types)) {
            LogUtil.warn(tableName + "表的数据类型枚举未配置", "insertIncrementTask", tableName);
            return false;
        }
        List<IncrementDataSynTask> toSave = Lists.newArrayList();
        for (DataType type : types) {
            IncrementDataSynTask incrementDataSynTask = new IncrementDataSynTask();
            incrementDataSynTask.setDataType(type.name());
            incrementDataSynTask.setDataTypeDecs(type.getDesc());
            incrementDataSynTask.setDataPkType(dataPkType);
            incrementDataSynTask.setDataPk(dataPk);
            incrementDataSynTask.setDataOperationType(operation);
            incrementDataSynTask.setDataTable(tableName);
            incrementDataSynTask.setTaskSource(taskSource);
            incrementDataSynTask.setExecuteStatus(ExecuteStatusEnum.INIT.name());
            toSave.add(incrementDataSynTask);
        }
        incrementDataSynTaskRepo.saveAllByHints(toSave, new Hints<IncrementDataSynTask>().ignoreNullValue(true));
        return true;
    }

    /**
     * 增量数据同步
     *
     * @param dataType       数据类型 {@link  cn.caijiajia.customercenter.migration.enums.DataType}
     * @param taskSourceEnum 任务来源
     * @param shardIndex     分片索引
     * @param shardTotal     分片总量
     * @param dataNumber     数据拉取条数
     * @param <T>            泛型
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public <T extends ISynData> void incrementDataSyn(String dataType, TaskSourceEnum taskSourceEnum, int shardIndex, int shardTotal, Integer dataNumber, boolean ordered) {
        if (dataNumber == null || dataNumber <= 0) {
            MigrationConfigs.DataSynConf dataSynConf = migrationConfigs.getHistoryDataSynConf().get("incrementFetchDataNumber");
            dataNumber = dataSynConf == null ? 200 : dataSynConf.getDataNumber();
        }
        if (dataNumber <= 0) {
            LogUtil.error("数据同步任务失败，未配置数据同步量", "incrementDataSyn");
            return;
        }
        // 1. 查询增量同步任务

        List<IncrementDataSynTask> tasks = incrementDataSynTaskRepo.getInitTasksByShard(dataType, taskSourceEnum, shardIndex, shardTotal, dataNumber, ordered);
        if (CollectionUtils.isEmpty(tasks)) {
            log.info("dataType:{}, taskSourceEnum:{},无增量任务处理，退出任务", dataType, taskSourceEnum);
            return;
        }

        // 2. 更新任务状态为处理中
        incrementDataSynTaskRepo.updateExecStatus(tasks, ExecuteStatusEnum.PROCESSING.name());

        // 3. 执行数据同步逻辑
        for (IncrementDataSynTask task : tasks) {
            incrementTaskHandler(task);
        }
        // 4. 保存任务
        incrementDataSynTaskRepo.updateBatchTaskByPrimaryKey(tasks);
    }

    /**
     * 增量任务处理类
     *
     * @param task 待处理任务
     * @param <T>
     */
    private <T extends ISynData> void incrementTaskHandler(IncrementDataSynTask task) {
        Exception exception = null;
        boolean success = false;
        try {
            // 3.1 获取数据同步处理类
            DataType dataType = DataType.valueOf(task.getDataType());
            @SuppressWarnings("unchecked")
            IDataSynHandle<T> dataSynHandle = (IDataSynHandle<T>) DataSynHandleFactory.getDataSynHandle(dataType);
            // todo 删除逻辑
            if (StringUtils.equalsIgnoreCase(task.getDataOperationType(), "delete")) {
                success = dataSynHandle.deleteData(task.getDataTable(), task.getDataPkType(), task.getDataPk());
            } else {
                // 3.2 执行数据同步
                List<T> dataList = dataSynHandle.fetchDataByPk(task);
                if (CollectionUtils.isEmpty(dataList)) {
                    // 3.3 如果没有数据，则更新任务状态为已完成
                    task.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
                    task.setErrorMsg("数据不存在");
                    task.setUpdatedAt(new Date());
                    return;
                }
                for (T data : dataList) {
                    try {
                        // 在不需要同步的灰度中
                        Map<String, MigrationConfigs.MigrationGrayConfig> grayConfigs = migrationConfigs.getMigrationGrayConfigs();
                        if (grayConfigs != null && grayConfigs.containsKey(dataType.getGrayConfigName())) {
                            if (grayConfigs.get(dataType.getGrayConfigName()).isNoSynGray(data.getUid())) {
                                LogUtil.info("数据不增量同步灰度内", "incrementDataSyn", data);
                                throw IDataSynHandle.SkipSynException.of("数据不增量同步灰度内");
                            }
                        }
                        // 3.4 执行数据同步
                        success = dataSynHandle.synIncrementData(data, task.getDataOperationType());
                        if (!success) {
                            break;
                        }
                    } catch (IDataSynHandle.SkipSynException e) {
                        // 3.5 跳过不处理
                        LogUtil.info("增量数据同步任务跳过", "incrementDataSyn", data);
                        exception = e;
                    }
                }
            }
        } catch (IDataSynHandle.SkipSynException e) {
            LogUtil.info("增量数据同步任务跳过", "incrementDataSyn", e, task);
            exception = e;
        } catch (Exception e) {
            // 3.6 如果同步失败，记录异常
            LogUtil.error("增量数据同步任务失败", "incrementDataSyn", e, task);
            exception = e;
        }
        // 3.7 执行结果处理
        processExecuteResult(exception, success, task);
        task.setUpdatedAt(new Date());
    }

    /**
     * 处理执行结果
     *
     * @param exception 异常
     * @param success   是否成功
     * @param task      任务
     */
    private void processExecuteResult(Exception exception, boolean success, IncrementDataSynTask task) {
        if (exception == null && success) {
            // 1. 任务成功，更新任务状态为已完成
            task.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
            task.setErrorMsg("同步成功");
            task.setRetryTimes((byte) 0);
        } else if (exception == null) {
            // 2. 任务执行成功，但未更新成功，不会增加重试次数
            task.setExecuteStatus(ExecuteStatusEnum.FAILED.name());
            task.setErrorMsg("同步失败");
        } else {
            // 3. 任务执行异常，更新任务状态为失败，增加重试次数
            boolean flag = exception instanceof IDataSynHandle.SkipSynException;
            task.setExecuteStatus(flag ? ExecuteStatusEnum.SKIP.name() : ExecuteStatusEnum.FAILED.name());
            String message = StringUtils.isEmpty(exception.getMessage()) ? "同步异常" : exception.getMessage();
            task.setErrorMsg(message.length() > 200 ? message.substring(0, 200) : message);
            task.setRetryTimes((byte) (task.getRetryTimes() + 1));
        }
    }

    /**
     * 增量任务手动补偿执行任务，此处忽略了历史执行的结果，直接强制重新执行
     *
     * @param incrementIdList
     */
    public void incrementDataManualSyn(List<Long> incrementIdList) {
        List<IncrementDataSynTask> incrementDataSynTasks = incrementDataSynTaskRepo.findIncrementTaskByIdList(incrementIdList);
        if (CollectionUtils.isNotEmpty(incrementDataSynTasks)) {
            for (IncrementDataSynTask task : incrementDataSynTasks) {
                incrementTaskHandler(task);
            }
            // 更新任务结果
            incrementDataSynTaskRepo.updateBatchTaskByPrimaryKey(incrementDataSynTasks);
        }
    }
}
