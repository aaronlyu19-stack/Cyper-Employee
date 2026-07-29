package cn.caijiajia.customercenter.migration.job.datacompare;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.customer.po.DataCompareResult;
import cn.caijiajia.customercenter.migration.enums.CompareResultEnum;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.datasyn.DataSynHandleFactory;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.registory.DataCompareResultRepo;
import cn.caijiajia.customercenter.migration.registory.IncrementDataSynTaskRepo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.customercenter.migration.job.datacompare.HistoryDataCompareService.getDataCompareType;

/**
 * 增量数据比对服务
 *
 * @author 付晓飞
 * @date 2024/8/17 上午11:09
 */
@Slf4j
@Service
public class DataCompareRetryService {

    @Resource
    private MigrationConfigs migrationConfigs;

    @Resource
    private IncrementDataSynTaskRepo incrementDataSynTaskRepo;

    @Resource
    private DataCompareResultRepo dataCompareResultRepo;

    @Resource
    private DataCompareRetryService proxy;

    @Resource
    private ModelMapper modelMapper;

    /**
     * 增量数据比对
     *
     * @param dataType       数据类型 {@link  DataType}
     * @param taskSourceEnum 任务来源
     * @param dataNumber     数据拉取条数
     * @param <T>            泛型
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public <T extends ISynData> void incrementDataCompare(String dataType, TaskSourceEnum taskSourceEnum, Integer dataNumber) {
        MigrationConfigs.DataCompareConf dataCompareConf = migrationConfigs.getDataCompareConf().get(dataType);
        if (dataNumber == null || dataNumber <= 0) {
            dataNumber = dataCompareConf == null ? 200 : dataCompareConf.getDataNumber();
        }
        if (dataNumber <= 0) {
            LogUtil.error("数据比对任务失败，未配置数据同步量", "incrementDataCompare");
            return;
        }
        // 1. 查询增量同步任务
        List<DataCompareResult> tasks = dataCompareResultRepo.fetchToCompare(dataType, dataNumber);
        if (CollectionUtils.isEmpty(tasks)) {
            log.info("dataType:{}, taskSourceEnum:{},无增量任务比对，退出任务", dataType, taskSourceEnum);
            return;
        }
        // 2. 更新任务状态为比对中
        dataCompareResultRepo.updateCompareStatus(tasks, CompareResultEnum.COMPARING.name());
        // 3. 执行数据比对逻辑
        for (DataCompareResult task : tasks) {
            proxy.incrementTaskHandler(task);
        }
    }

    /**
     * 增量任务处理类
     *
     * @param task 待处理任务
     * @param <T>
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public <T extends ISynData> void incrementTaskHandler(DataCompareResult task) {
        Exception exception = null;
        boolean success = false;
        try {
            // 3.1 获取数据比对处理类
            DataType dataType = getDataCompareType(task.getDataType());
            @SuppressWarnings("unchecked")
            IDataSynHandle<T> dataCompareHandle = (IDataSynHandle<T>) DataSynHandleFactory.getDataSynHandle(dataType);
            // 3.2 执行数据比对
            List<T> dataList = dataCompareHandle.fetchDataByPk(task.getDataTable(), task.getDataPkType(), task.getDataPk());
            if (CollectionUtils.isEmpty(dataList)) {
                // 3.3 如果没有数据
                success = dataCompareHandle.compareData(null, task.getDataPkType(), task.getDataPk());
            } else {
                for (T data : dataList) {
                    try {
                        // 3.4 执行数据比对
                        success = dataCompareHandle.compareData(data, task.getDataPkType(), task.getDataPk());
                        if (!success) {
                            break;
                        }
                    } catch (IDataSynHandle.SkipSynException e) {
                        // 3.5 跳过不处理
                        LogUtil.info("增量数据比对任务跳过", "incrementDataCompare", data);
                        exception = e;
                    }
                    log.info("数据比对完成，比对任务:{}，原数据:{}，比对结果:{}，是否跳过:{}", JSON.toJSONString(task), JSON.toJSONString(data), success, exception == null);
                }
            }
        } catch (Exception e) {
            // 3.6 如果同步失败，记录异常
            LogUtil.error("增量数据比对任务失败", "incrementDataCompare", e, task);
            exception = e;
        }
        // 3.7 执行结果处理
        processCompareResult(exception, success, task);
        // 4. 保存比对结果
        task.setUpdatedAt(new Date());
        dataCompareResultRepo.updateByPrimaryKey(task);
    }

    /**
     * 处理执行结果
     *
     * @param exception 异常
     * @param success   是否成功
     * @param task      任务
     * @return
     */
    public void processCompareResult(Exception exception, boolean success, DataCompareResult task) {
        if (exception == null && success) {
            // 1. 任务成功，更新任务比对状态为已比对
            task.setCompareResult(CompareResultEnum.PASS.name());
            task.setErrorMsg(CompareResultEnum.PASS.getDesc());
        } else if (exception == null) {
            // 2. 任务执行成功，但未更新成功，不会增加重试次数
            task.setCompareResult(CompareResultEnum.REJECTED.name());
            task.setErrorMsg("比对失败");
        } else {
            // 3. 任务执行异常，更新任务状态为失败，增加重试次数
            boolean flag = exception instanceof IDataSynHandle.SkipSynException;
            task.setCompareResult(flag ? CompareResultEnum.SKIP.name() : CompareResultEnum.REJECTED.name());
            String message = StringUtils.isEmpty(exception.getMessage()) ? "比对异常" : exception.getMessage();
            task.setErrorMsg(message.length() > 200 ? message.substring(0, 200) : message);
            task.setRetryTimes((byte) (task.getRetryTimes() + 1));
        }
    }

    /**
     * 增量任务手动补偿执行任务，此处忽略了历史执行的结果，直接强制重新执行
     *
     * @param incrementIdList
     */
    public void incrementDataManualCompare(List<Long> incrementIdList) {
        List<DataCompareResult> dataCompareTasks = dataCompareResultRepo.findTaskByIdList(incrementIdList);
        if (CollectionUtils.isNotEmpty(dataCompareTasks)) {
            for (DataCompareResult task : dataCompareTasks) {
                incrementTaskHandler(task);
            }
        }
    }

    /**
     * 构建数据对比结果.
     * 当数据比对任务完成后（无论成功还是失败），此方法被调用以构建数据对比结果对象.
     * 该方法处理了将同步任务信息和结果映射到数据对比结果对象中，并对异常类型进行了判断，
     * 以区分不同的比对结果（跳过比对或比对失败）.
     *
     * @param compareTask 数据比对任务对象，用于提取任务相关信息以填充结果对象.
     * @param e       异常对象，用于判断同步失败的原因并提取错误信息.
     * @return 返回一个DataCompareResult对象，其中包含了同步任务的相关信息和结果.
     */
    private <T extends ISynData> DataCompareResult buildDataCompareResult(IncrementDataSynTask compareTask,
                                                                          Exception e) {
        DataCompareResult compareResult = modelMapper.map(compareTask, DataCompareResult.class);
        if (e instanceof IDataSynHandle.SkipSynException) {
            compareResult.setCompareResult(CompareResultEnum.SKIP.name());
        } else {
            compareResult.setCompareResult(CompareResultEnum.REJECTED.name());
        }
        compareResult.setId(null);
        String message = e == null || e.getMessage() == null ? "比对失败" : e.getMessage();
        compareResult.setErrorMsg(message.length() > 200 ? message.substring(0, 200) : message);
        return compareResult;
    }
}
