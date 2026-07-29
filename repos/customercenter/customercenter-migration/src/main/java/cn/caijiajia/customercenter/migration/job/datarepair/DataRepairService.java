package cn.caijiajia.customercenter.migration.job.datarepair;

import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.customer.po.DataCompareResult;
import cn.caijiajia.customercenter.migration.enums.CompareResultEnum;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.datacompare.DataCompareRetryService;
import cn.caijiajia.customercenter.migration.job.datasyn.DataSynHandleFactory;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.registory.DataCompareResultRepo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.customercenter.migration.job.datacompare.HistoryDataCompareService.getDataCompareType;

/**
 * 对数差异数据修复处理类
 *
 * @author 黄昊
 * @date 2024/9/13 1:47 PM
 */
@Service
@Slf4j
public class DataRepairService {

    @Resource
    private DataCompareResultRepo dataCompareResultRepo;

    @Resource
    private DataCompareRetryService dataCompareRetryService;

    @Resource
    private DataRepairService proxy;

    @Resource
    private MigrationConfigs migrationConfigs;

    /**
     * 数据修复job
     *
     * @param dataType             数据类型
     * @param dataNumber           一次查询条数
     * @param dataCompareResultIds 手动指定修复的数据主键id
     */
    public void dataRepair(String dataType, Integer dataNumber, List<Integer> dataCompareResultIds) {
        if (dataNumber == null || dataNumber <= 0) {
            dataNumber = 200;
        }
        int retryTimes;
        if (Objects.nonNull(migrationConfigs.getDataCompareConf()) && Objects.nonNull(migrationConfigs.getDataCompareConf().get(dataType))) {
            MigrationConfigs.DataCompareConf dataCompareConf = migrationConfigs.getDataCompareConf().get(dataType);
            retryTimes = dataCompareConf.getRetryTimes();
        } else {
            retryTimes = 5;
        }
        Integer finalDataNumber = dataNumber;
        List<DataCompareResult> taskList;
        if (dataCompareResultIds != null && !dataCompareResultIds.isEmpty()) {
            taskList = fetchToRepairAndCompare(dataType, dataCompareResultIds, finalDataNumber, retryTimes);
        } else {
            taskList = LockUtil.lock(DataType.valueOf(dataType).getLockKey() + ":repair",
                    () -> fetchToRepairAndCompare(dataType, dataCompareResultIds, finalDataNumber, retryTimes));
        }
        // 3. 执行数据比对逻辑
        for (DataCompareResult task : taskList) {
            dataRepairHandler(task);
        }
    }

    /**
     * 数据修复处理
     *
     * @param task 需要修复的数据
     */
    public <T extends ISynData> void dataRepairHandler(DataCompareResult task) {
        Exception exception = null;
        boolean success = false;
        try {
            // 3.1 获取数据比对处理类
            DataType dataType = getDataCompareType(task.getDataType());
            @SuppressWarnings("unchecked")
            IDataSynHandle<T> dataCompareHandle = (IDataSynHandle<T>) DataSynHandleFactory.getDataSynHandle(dataType);
            // 3.2 执行数据比对
            List<T> dataList = dataCompareHandle.fetchDataByPk(task.getDataTable(), task.getDataPkType(), task.getDataPk());
            if (CollectionUtils.isNotEmpty(dataList)) {
                for (T data : dataList) {
                    try {
                        // 3.3 执行数据修复
                        success = dataCompareHandle.dataRepair(data, task.getDataPkType(), task.getDataPk(), task.getErrorMsg());
                        if (!success) {
                            break;
                        }
                    } catch (IDataSynHandle.SkipSynException e) {
                        // 3.4 跳过不处理
                        LogUtil.info("增量数据比对任务跳过", "incrementDataCompare", data);
                        exception = e;
                    }
                    log.info("数据修复比对完成，比对任务:{}，原数据:{}，比对结果:{}，是否跳过:{}", JSON.toJSONString(task), JSON.toJSONString(data), success, exception == null);
                }
            } else {
                success = dataCompareHandle.dataRepair(null, task.getDataPkType(), task.getDataPk(), task.getErrorMsg());
            }
        } catch (Exception e) {
            // 3.5 如果同步失败，记录异常
            LogUtil.error("数据修复比对任务失败", "dataRepair", e, task);
            exception = e;
        }
        // 3.6 执行结果处理
        dataCompareRetryService.processCompareResult(exception, success, task);
        // 3.7 保存比对结果
        task.setUpdatedAt(new Date());
        dataCompareResultRepo.updateByPrimaryKey(task);
    }

    public List<DataCompareResult> fetchToRepairAndCompare(String dataType, List<Integer> dataCompareResultIds, Integer dataNumber, Integer retryTimes){
        // 1. 查询增量同步任务
        List<DataCompareResult> tasks = dataCompareResultRepo.fetchToRepairAndCompare(dataType, dataCompareResultIds, dataNumber, retryTimes);
        if (CollectionUtils.isEmpty(tasks)) {
            log.info("dataType:{}, 无异常任务比对，退出任务", dataType);
            return new ArrayList<>();
        }
        // 2. 更新任务状态为比对中
        dataCompareResultRepo.updateCompareStatus(tasks, CompareResultEnum.REPAIRING.name());
        return tasks;
    }

}
