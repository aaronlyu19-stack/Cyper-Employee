package cn.caijiajia.customercenter.migration.job.datacompare;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.customer.po.DataCompareResult;
import cn.caijiajia.customercenter.migration.enums.CompareResultEnum;
import cn.caijiajia.customercenter.migration.enums.CompareStatusEnum;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.datasyn.DataSynHandleFactory;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.registory.DataCompareResultRepo;
import cn.caijiajia.customercenter.migration.registory.IncrementDataSynTaskRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 增量数据比对服务
 *
 * @author 付晓飞
 * @date 2024/8/17 上午11:09
 */
@Slf4j
@Service
public class IncrementDataCompareService {

    @Resource
    private MigrationConfigs migrationConfigs;

    @Resource
    private IncrementDataSynTaskRepo incrementDataSynTaskRepo;

    @Resource
    private DataCompareResultRepo dataCompareResultRepo;

    @Resource
    private IncrementDataCompareService proxy;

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
            LogUtil.error("数据同步任务失败，未配置数据同步量", "incrementDataCompare");
            return;
        }
        // 1. 查询增量同步任务
        List<IncrementDataSynTask> tasks = incrementDataSynTaskRepo.fetchToCompare(dataType, taskSourceEnum, dataNumber, dataCompareConf.getCompareBeginId());
        if (CollectionUtils.isEmpty(tasks)) {
            log.info("dataType:{}, taskSourceEnum:{},无增量任务比对，退出任务", dataType, taskSourceEnum);
            return;
        }
        // 2. 执行数据比对逻辑
        for (IncrementDataSynTask task : tasks) {
            proxy.incrementTaskHandler(task);
        }
    }

    /**
     * 增量任务处理类
     *
     * @param task 待处理任务
     * @param <T>
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public <T extends ISynData> void incrementTaskHandler(IncrementDataSynTask task) {
        Exception exception = null;
        boolean success = false;
        try {
            // 3.1 获取数据比对处理类
            DataType dataType = DataType.valueOf(task.getDataType());
            @SuppressWarnings("unchecked")
            IDataSynHandle<T> dataCompareHandle = (IDataSynHandle<T>) DataSynHandleFactory.getDataSynHandle(dataType);
            // 3.2 执行数据比对
            List<T> dataList = dataCompareHandle.fetchDataByPk(task);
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
                        LogUtil.info("增量数据同步任务跳过", "incrementDataCompare", data);
                        exception = e;
                    }
                }
            }
        } catch (Exception e) {
            // 3.6 如果同步失败，记录异常
            LogUtil.error("增量数据对比失败", "incrementDataCompare", e, task);
            exception = e;
        }
        // 3.7 执行结果处理
        DataCompareResult dataCompareResult = processCompareResult(exception, success, task);
        // 4. 保存比对结果
        if (dataCompareResult != null) {
            dataCompareResultRepo.save(dataCompareResult);
        }
        task.setUpdatedAt(new Date());
        incrementDataSynTaskRepo.updateByPrimaryKeyHints(task, new Hints<IncrementDataSynTask>().ignoreNullValue(true));
    }

    /**
     * 处理执行结果
     *
     * @param exception 异常
     * @param success   是否成功
     * @param task      任务
     * @return
     */
    private DataCompareResult processCompareResult(Exception exception, boolean success, IncrementDataSynTask task) {
        if (exception == null && success) {
            // 1. 任务成功，更新任务比对状态为已比对
            task.setCompareStatus(CompareStatusEnum.COMPARED.getCode());
        } else {
            // 2. 任务执行不成功，更新任务比对状态为失败，并新增数据比对任务
            task.setCompareStatus(CompareStatusEnum.COMPARE_FAILED.getCode());
            return buildDataCompareResult(task, exception);
        }
        return null;
    }

    /**
     * 增量任务手动补偿执行任务，此处忽略了历史执行的结果，直接强制重新执行
     *
     * @param incrementIdList
     */
    public void incrementDataManualCompare(List<Long> incrementIdList) {
        List<IncrementDataSynTask> incrementDataSynTasks = incrementDataSynTaskRepo.findIncrementTaskByIdList(incrementIdList);
        if (CollectionUtils.isNotEmpty(incrementDataSynTasks)) {
            for (IncrementDataSynTask task : incrementDataSynTasks) {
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
     * @param e           异常对象，用于判断同步失败的原因并提取错误信息.
     * @return 返回一个DataCompareResult对象，其中包含了同步任务的相关信息和结果.
     */
    private <T extends ISynData> DataCompareResult buildDataCompareResult(IncrementDataSynTask compareTask,
                                                                          Exception e) {
        DataCompareResult compareResult = modelMapper.map(compareTask, DataCompareResult.class);
        // 复制过来的数据带有原有的创建时间和更新时间，需要删除
        compareResult.setCreatedAt(null);
        compareResult.setUpdatedAt(null);
        compareResult.setDataType(compareTask.getDataType() + "_COMPARE");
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
}
