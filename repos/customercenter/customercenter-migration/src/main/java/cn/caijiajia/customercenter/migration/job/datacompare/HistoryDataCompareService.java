package cn.caijiajia.customercenter.migration.job.datacompare;

import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.customer.po.DataCompareResult;
import cn.caijiajia.customercenter.migration.enums.CompareResultEnum;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.enums.ExecuteStatusEnum;
import cn.caijiajia.customercenter.migration.job.datasyn.DataSynHandleFactory;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.po.HistoryDataSynTask;
import cn.caijiajia.customercenter.migration.registory.DataCompareResultRepo;
import cn.caijiajia.customercenter.migration.registory.HistoryDataSynTaskRepo;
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
 * 历史数据比对服务
 *
 * @author 付晓飞
 * @date 2024/8/17 上午11:10
 */
@Slf4j
@Service
public class HistoryDataCompareService {

    @Resource
    private HistoryDataSynTaskRepo historyDataSynTaskRepo;

    @Resource
    private DataCompareResultRepo dataCompareResultRepo;

    @Resource
    private MigrationConfigs migrationConfigs;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private HistoryDataCompareService proxy;

    /**
     * 数据同步任务
     */
    public void dataCompare(DataType dataType, Integer dataNumber) {
        if (dataNumber == null || dataNumber <= 0) {
            MigrationConfigs.DataCompareConf dataCompareConf = migrationConfigs.getDataCompareConf().get(dataType.name());
            dataNumber = dataCompareConf == null ? 2000 : dataCompareConf.getDataNumber();
        }
        if (dataNumber <= 0) {
            LogUtil.error("数据比对任务失败，未配置数据比对量", "historyDataCompare", dataType.name());
            return;
        }
        Integer finalDataNumber = dataNumber;
        HistoryDataSynTask task = LockUtil.lock(dataType.getLockKey(), () -> buildHistoryDataCompareTask(dataType, finalDataNumber));
        if (task == null) {
            LogUtil.warn("数据同步任务不存在，请检查任务是否结束", "historyDataCompare", dataType.name());
            return;
        }
        proxy.dataCompare(task);
    }

    /**
     * 数据比对异常任务重试
     * @param dataType 数据类型
     */
    public void dataCompareRetry(DataType dataType) {
        HistoryDataSynTask task = LockUtil.lock(dataType.getLockKey(), () -> queryHistoryDataCompareRetryTask(dataType));
        if (task == null) {
            return;
        }
        proxy.dataCompare(task);
    }

    /**
     * 数据同步任务
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public <T extends ISynData> void dataCompare(HistoryDataSynTask compareTask) {
        // 1. 参数校验
        LogUtil.info("当前任务执行参数", "historyDataCompare", JSON.toJSONString(compareTask));
        try {
            @SuppressWarnings("unchecked")
            IDataSynHandle<T> dataSynHandle = (IDataSynHandle<T>) DataSynHandleFactory.getDataSynHandle(getDataCompareType(compareTask.getDataType()));
            List<T> data = dataSynHandle.fetchData(compareTask.getMinId(), compareTask.getMaxId());
            if (CollectionUtils.isEmpty(data)) {
                compareTask.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
                historyDataSynTaskRepo.updateByPrimaryKey(compareTask);
                return;
            }
            List<DataCompareResult> compareResults = new ArrayList<>();
            for (T t : data) {
                try {
                    boolean success = dataSynHandle.compareData(t, "ID", t.getId());
                    if (!success) {
                        DataCompareResult task = buildDataCompareResult(compareTask, t, null);
                        compareResults.add(task);
                    }
                } catch (Exception e) {
                    LogUtil.warn("单条数据比对任务失败", "historyDataCompare", e, t, compareTask.getTaskCode());
                    DataCompareResult task = buildDataCompareResult(compareTask, t, e);
                    compareResults.add(task);
                }
            }
            if (!compareResults.isEmpty()) {
                int i = dataCompareResultRepo.saveAllByHints(compareResults, new Hints<DataCompareResult>().ignoreNullValue(true));
                LogUtil.info("数据同步失败任务保存为增量数据同步任务", "historyDataCompare", i, compareTask.getTaskCode());
            }
            compareTask.setExecuteStatus(ExecuteStatusEnum.SUCCESS.name());
            historyDataSynTaskRepo.updateByPrimaryKey(compareTask);
        } catch (Exception e) {
            LogUtil.error("批次数据比对任务失败", "historyDataCompare", e, compareTask.getTaskCode());
            compareTask.setExecuteStatus(ExecuteStatusEnum.FAILED.name());
            String message = e.getMessage();
            compareTask.setErrorMsg(StringUtils.isNotBlank(message) && message.length() > 200 ? message.substring(0, 200) : message);
            historyDataSynTaskRepo.updateByPrimaryKey(compareTask);
        }
    }

    /**
     * 构建数据对比结果.
     * 当数据比对任务完成后（无论成功还是失败），此方法被调用以构建数据对比结果对象.
     * 该方法处理了将同步任务信息和结果映射到数据对比结果对象中，并对异常类型进行了判断，
     * 以区分不同的比对结果（跳过比对或比对失败）.
     *
     * @param compareTask 数据比对任务对象，用于提取任务相关信息以填充结果对象.
     * @param t       实现了ISynData接口的数据对象，用于获取数据的唯一标识符.
     * @param e       异常对象，用于判断同步失败的原因并提取错误信息.
     * @return 返回一个DataCompareResult对象，其中包含了同步任务的相关信息和结果.
     */
    private <T extends ISynData> DataCompareResult buildDataCompareResult(HistoryDataSynTask compareTask,
                                                                          T t,
                                                                          Exception e) {
        DataCompareResult compareResult = modelMapper.map(compareTask, DataCompareResult.class);
        compareResult.setDataPkType("ID");
        compareResult.setDataPk(String.valueOf(t.getId()));
        if (e instanceof IDataSynHandle.SkipSynException) {
            compareResult.setCompareResult(CompareResultEnum.SKIP.name());
        } else {
            compareResult.setCompareResult(CompareResultEnum.REJECTED.name());
        }
        compareResult.setId(null);
        compareResult.setCompareType("ONE_BY_ONE");
        String message = e == null || e.getMessage() == null ? "比对失败" : e.getMessage();
        compareResult.setErrorMsg(message.length() > 200 ? message.substring(0, 200) : message);
        return compareResult;
    }

    /**
     * 构建历史数据同步任务
     *
     * @param dataType   数据类型
     * @param dataNumber 同步数据量
     * @return 历史数据同步任务
     */
    private HistoryDataSynTask buildHistoryDataCompareTask(DataType dataType, Integer dataNumber) {
        Long maxId = historyDataSynTaskRepo.queryMaxIdByDataType(getDataCompareType(dataType));
        if (maxId == null) {
            maxId = 0L;
        }
        Map<String, MigrationConfigs.DataCompareConf> dataCompareConf = migrationConfigs.getDataCompareConf();
        if (dataCompareConf.containsKey(dataType.name()) && maxId + 1 > dataCompareConf.get(dataType.name()).getMaxId()) {
            return null;
        }
        HistoryDataSynTask synTask = new HistoryDataSynTask();
        synTask.setDataType(getDataCompareType(dataType));
        synTask.setDataTypeDecs(dataType.getDesc());
        synTask.setDataTable(dataType.getDataTable());
        synTask.setExecuteStatus(ExecuteStatusEnum.PROCESSING.name());
        synTask.setMinId(maxId + 1);
        maxId = maxId + dataNumber;
        if (dataCompareConf.containsKey(dataType.name()) && maxId > dataCompareConf.get(dataType.name()).getMaxId()) {
            maxId = dataCompareConf.get(dataType.name()).getMaxId();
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
    private HistoryDataSynTask queryHistoryDataCompareRetryTask(DataType dataType) {
        HistoryDataSynTask task = historyDataSynTaskRepo.queryRetryTask(getDataCompareType(dataType));
        if (task != null) {
            task.setExecuteStatus(ExecuteStatusEnum.PROCESSING.name());
            historyDataSynTaskRepo.updateByPrimaryKey(task);
        }
        return task;
    }

    /**
     * @param taskCodes 需要补偿的任务codes
     */
    public void manualSataCompareRetry(List<String> taskCodes) {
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
                proxy.dataCompare(task);
            }
        });
    }

    private  String getDataCompareType(DataType dataType) {
        return dataType.name() + "_COMPARE";
    }

    public static DataType getDataCompareType(String dataType) {
        return DataType.valueOf(dataType.replace("_COMPARE", ""));
    }

}
