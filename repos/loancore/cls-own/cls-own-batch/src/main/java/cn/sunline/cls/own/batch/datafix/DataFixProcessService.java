package cn.sunline.cls.own.batch.datafix;

import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateTask;
import cn.sunline.cls.own.batch.datafix.bo.DataFixExternalData;
import cn.sunline.cls.own.batch.datafix.impl.*;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateTaskStatus;
import cn.sunline.cls.own.batch.datamigrate.enums.TaskType;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * <pre>
 * 数据修复通用类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
@Service
public class DataFixProcessService {

    public Logger log = LoggerFactory.getLogger(getClass());

    private static final int MAX_WAIT_TASK_COUNT = 500;

    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private TableUidFixService tableUidFixService;
    @Autowired
    private StmtDayUpdateService stmtDayUpdateService;
    @Autowired
    private StmtEnjoySetupService stmtEnjoySetupService;
    @Autowired
    private ReverseGuaranteeEntityService reverseGuaranteeEntityService;
    @Autowired
    private AdjustFixServiceImpl adjustFixService;
    @Autowired
    private LoanExtFixService loanExtFixService;

    /**
     * 修复数据
     *
     * @param externalData
     * @throws InterruptedException
     */
    public void processFix(DataFixExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        TaskType fixType = TaskType.valueOf(externalData.getFixType());
        try {
            // 获取修复任务
            IDataFixService dataFixService = fetchFixService(fixType);
            if (dataFixService == null) {
                log.warn("fixType {} not support", fixType);
                return;
            }
            // 获取状态是同步成功的数据迁移任务
            // 分区分页获取已同步的明细数据
            List<DataMigrateDetail> dataMigrateDetails = this.queryNeedHandleData(externalData, DataMigrateDetailStatus.INIT, fixType);
            this.handle(scheduler, dataMigrateDetails, dataFixService::doFix);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 获取数据修复服务类
     *
     * @param fixType
     * @return
     */
    private IDataFixService fetchFixService(TaskType fixType) {
        switch (fixType) {
            case FIX_UID:
                return tableUidFixService;
            case STMT_DAY_UPDATE:
                return stmtDayUpdateService;
            case STMT_ENJOY_SETUP:
                return stmtEnjoySetupService;
            case REVERSE_GUARANTEE:
                return reverseGuaranteeEntityService;
            case ADJUST_FIX:
            return adjustFixService;
            case LOAN_EXT_FIX:
                return loanExtFixService;
            default:
                return null;
        }
    }

    /**
     * 执行方法
     *
     * @param scheduler
     * @param details
     * @param consumer
     * @throws InterruptedException
     */
    private void handle(SchedulerExt scheduler, List<DataMigrateDetail> details, Consumer<DataMigrateDetail> consumer) throws InterruptedException {
        if (CollectionUtils.isNotEmpty(details)) {
            for (DataMigrateDetail detail : details) {
                SchedulerUtils.scheduler(scheduler, detail, consumer);
            }
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread
     * @return
     */
    private SchedulerExt getSchedulerExt(Integer nThread) {
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        return scheduler;
    }

    /**
     * 获取待处理明细数据
     *
     * @param externalData
     * @param detailStatus
     * @return
     */
    private List<DataMigrateDetail> queryNeedHandleData(DataFixExternalData externalData, DataMigrateDetailStatus detailStatus, TaskType taskType) {
        List<DataMigrateDetail> details = Lists.newArrayList();
        List<DataMigrateTask> dataMigrateTasks = dataMigrateTaskService.queryDataMigrateTask(DataMigrateTaskStatus.SUCCESS, taskType);
        if (CollectionUtils.isNotEmpty(dataMigrateTasks)) {
            // 分区分页获取待处理的明细数据
            Integer limit = externalData.getLimit();
            Integer shardingTotal = externalData.getShardingTotal();
            Integer shardingItem = externalData.getShardingItem();
            List<Long> taskIds = dataMigrateTasks.stream().map(DataMigrateTask::getId).distinct().collect(Collectors.toList());
            details = dataMigrateTaskService.queryDataMigrateDetail(taskIds, detailStatus, limit, shardingTotal, shardingItem);
        }
        return details;
    }
}
