package cn.sunline.cls.own.batch.datamigrate.arch;

import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateTask;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.bo.ClsLoanArchExternalData;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateTaskStatus;
import cn.sunline.cls.own.batch.datamigrate.enums.TaskType;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * <pre>
 * 归档订单流程服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@Service
public class LoanArchProcessService {

    public static final int MAX_WAIT_TASK_COUNT = 500;

    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private LoanArchService loanArchService;
    @Autowired
    private LoanSnapshotArchService loanSnapshotArchService;

    /**
     * 保存已归档订单对应用户
     *
     * @param externalData
     * @return
     */
    public void processArchLoanInfo(ClsLoanArchExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        try {
            // 获取状态是同步成功的数据迁移任务
            // 分区分页获取初始化的明细数据
            List<DataMigrateDetail> dataMigrateDetails = this.queryNeedHandleData(externalData, DataMigrateDetailStatus.INIT, TaskType.ARCH_HBASE);
            this.arch(scheduler, dataMigrateDetails, loanArchService::archLoanInfo);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }

    }

    /**
     * 保存已归档订单对应用户
     *
     * @param externalData
     * @return
     */
    public void processArchUser(ClsLoanArchExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        try {
            // 获取状态是同步成功的数据迁移任务
            // 分区分页获取处理中的明细数据
            List<DataMigrateDetail> dataMigrateDetails = this.queryNeedHandleData(externalData, DataMigrateDetailStatus.PROCESSING, TaskType.ARCH_HBASE);
            this.arch(scheduler, dataMigrateDetails, loanArchService::archUser);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }

    }

    /**
     * 删除已归档订单相关数据
     *
     * @param externalData
     * @return
     */
    public void processDeleteLoanInfo(ClsLoanArchExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        try {
            // 获取状态是同步成功的数据迁移任务
            // 分区分页获取已同步的明细数据
            List<DataMigrateDetail> dataMigrateDetails = this.queryNeedHandleData(externalData, DataMigrateDetailStatus.SYNC, TaskType.ARCH_HBASE);
            this.arch(scheduler, dataMigrateDetails, loanArchService::deleteLoanInfo);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }

    }

    /**
     * 回滚已归档订单相关数据
     *
     * @param externalData
     * @return
     */
    public void processRollbackLoanInfo(ClsLoanArchExternalData externalData) {
        List<String> billNos = externalData.getBillNos();
        if (CollectionUtils.isNotEmpty(billNos)) {
            billNos.forEach(billNo -> loanArchService.rollbackLoanInfo(billNo));
        }

    }


    /**
     * 归档已结清订单放款时分期计划快照
     * @param externalData
     */
    public void processArchLoanSnapshot(ClsLoanArchExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        try {
            // 获取状态是初始化的数据迁移任务
            // 分区分页获取已同步的明细数据
            List<DataMigrateDetail> dataMigrateDetails = this.queryNeedHandleData(externalData, DataMigrateDetailStatus.INIT, TaskType.ARCH_LOAN_SNAPSHOT);
            this.arch(scheduler, dataMigrateDetails, loanSnapshotArchService::archLoanSnapshot);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 删除已归档订单放款时分期计划快照
     * @param externalData
     */
    public void processDeleteLoanSnapshot(ClsLoanArchExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getnThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        try {
            // 获取状态是同步成功的数据迁移任务
            // 分区分页获取已同步的明细数据
            List<DataMigrateDetail> dataMigrateDetails = this.queryNeedHandleData(externalData, DataMigrateDetailStatus.SYNC, TaskType.ARCH_LOAN_SNAPSHOT);
            this.arch(scheduler, dataMigrateDetails, loanSnapshotArchService::deleteLoanSnapshot);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    /**
     * 获取待处理明细数据
     *
     * @param externalData
     * @param detailStatus
     * @return
     */
    private List<DataMigrateDetail> queryNeedHandleData(ClsLoanArchExternalData externalData, DataMigrateDetailStatus detailStatus, TaskType taskType) {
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
     * 执行归档方法
     *
     * @param scheduler
     * @param details
     * @param consumer
     * @throws InterruptedException
     */
    private void arch(SchedulerExt scheduler, List<DataMigrateDetail> details, Consumer<DataMigrateDetail> consumer) throws InterruptedException {
        if (CollectionUtils.isNotEmpty(details)) {
            for (DataMigrateDetail detail : details) {
                SchedulerUtils.scheduler(scheduler, detail, consumer);
            }
        }
    }

}
