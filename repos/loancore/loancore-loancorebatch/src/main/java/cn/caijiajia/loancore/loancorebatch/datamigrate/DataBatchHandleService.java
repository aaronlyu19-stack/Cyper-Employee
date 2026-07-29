package cn.caijiajia.loancore.loancorebatch.datamigrate;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.DataBatchHandleExternalData;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.DataMigrateTaskStatus;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.TaskType;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.*;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx.*;
import cn.caijiajia.loancore.loancorebatch.datamigrate.migrate.DataMigrateTaskService;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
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
@Slf4j
public class DataBatchHandleService {

    private static final int MAX_WAIT_TASK_COUNT = 500;

    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private CustomerDataInitMigrate customerDataInitMigrate;
    @Autowired
    private AccountDataInitMigrate accountDataInitMigrate;
    @Autowired
    private ClsLoanDataMigrate clsLoanDataMigrate;
    @Autowired
    private ClsLoanFeeRateMigrate clsLoanFeeRateMigrate;
    @Autowired
    private ClsLoanRegDataMigrate clsLoanRegDataMigrate;
    @Autowired
    private ClsLoanTagDataMigrate clsLoanTagDataMigrate;
    @Autowired
    private ClsTermDataMigrate clsTermDataMigrate;
    @Autowired
    private ClsTermTagDataMigrate clsTermTagDataMigrate;
    @Autowired
    private CustomerSummaryDataRefresh customerSummaryDataRefresh;

    @Autowired
    private ZHXCustomerLoanSync zhxCustomerLoanSync;
    @Autowired
    private ZHXCustomerSubLoanSync zhxCustomerSubLoanSync;
    @Autowired
    private ZHXCustomerTermSync zhxCustomerTermSync;
    @Autowired
    private ZHXCustomerSubTermSync zhxCustomerSubTermSync;
    @Autowired
    private ZHXFundLoanSync zhxFundLoanSync;
    @Autowired
    private ZHXFundSubLoanSync zhxFundSubLoanSync;
    @Autowired
    private ZHXFundTermSync zhxFundTermSync;
    @Autowired
    private ZHXFundSubTermSync zhxFundSubTermSync;
    @Autowired
    private ZHXLoanReportOrderSync zhxLoanReportOrderSync;
    @Autowired
    private ZHXGuaranteeBankInfoSync zhxGuaranteeBankInfoSync;
    @Autowired
    private ZHXCustomerSummaryDataRefresh zhxCustomerSummaryDataRefresh;
    @Autowired
    private ZHXRepayTimeFix zhxRepayTimeFix;
    @Autowired
    private ZHXFixOverdueDays zhxFixOverdueDays;
    @Autowired
    private ZHXCustomerTermLogSync zhxCustomerTermLogSync;
    @Autowired
    private ZHXCustomerLoanLogSync zhxCustomerLoanLogSync;
    @Autowired
    private ZHXDeleteByUid zhxDeleteByUid;
    @Autowired
    private ZHXFixBillNo zhxFixBillNo;
    @Autowired
    private ZHXFixAccountNo zhxFixAccountNo;

    /**
     * 修复数据
     *
     * @param externalData 待处理数据
     * @throws InterruptedException 处理异常
     */
    public void process(DataBatchHandleExternalData externalData) throws InterruptedException {
        Integer nThread = externalData.getNThread();
        SchedulerExt scheduler = getSchedulerExt(nThread);
        TaskType taskType = TaskType.valueOf(externalData.getTaskType());
        try {
            // 获取修复任务
            IDataHandleService dataHandleService = fetchFixService(taskType);
            if (dataHandleService == null) {
                log.warn("taskType {} not support", taskType);
                return;
            }
            // 获取状态是同步成功的数据迁移任务
            // 分区分页获取已同步的明细数据
            List<DataMigrateDetailDO> dataMigrateDetails = this.queryNeedHandleData(externalData, taskType);
            this.handle(scheduler, dataMigrateDetails, dataHandleService);
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    private void dataDeal(IDataHandleService dataHandleService, DataMigrateDetailDO detail) {
        try {
            // 订单uid修复数据
            dataHandleService.handle(detail);
            // 更新明细处理状态
            detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
            dataMigrateTaskService.saveSyncDataDetail(detail);
        } catch (Exception e) {
            // 分布式锁超时时，忽略处理等待下次重试
            if (e.getMessage().equals(ErrorResponseEnum.DISTRIBUTED_LOCK_TIMEOUT.getMsg())) {
                return;
            }
            log.warn("dataDetail handle error,uid：{},impl:{}", detail.getUid(), dataHandleService, e);
            detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
            detail.setComment(StringUtils.left(e.getMessage(), 500));
            dataMigrateTaskService.saveSyncDataDetail(detail);
        }
    }


    /**
     * 获取数据修复服务类
     *
     * @param taskType
     * @return
     */
    private IDataHandleService fetchFixService(TaskType taskType) {
        switch (taskType) {
            case CUSTOMER_INIT:
                return customerDataInitMigrate;
            case ACCOUNT_INIT:
                return accountDataInitMigrate;
            case CLS_LOAN_MIGRATE:
                return clsLoanDataMigrate;
            case CLS_LOAN_REG_MIGRATE:
                return clsLoanRegDataMigrate;
            case CLS_TERM_MIGRATE:
                return clsTermDataMigrate;
            case CUSTOMER_SUMMARY_REFRESH:
                return customerSummaryDataRefresh;
            case CLS_LOAN_TAG_MIGRATE:
                return clsLoanTagDataMigrate;
            case CLS_TERM_TAG_MIGRATE:
                return clsTermTagDataMigrate;
            case CLS_LOAN_FEE_RATE_SYNC:
                return clsLoanFeeRateMigrate;

            case ZHX_CUSTOMER_LOAN_SYNC:
                return zhxCustomerLoanSync;
            case ZHX_CUSTOMER_SUB_LOAN_SYNC:
                return zhxCustomerSubLoanSync;
            case ZHX_CUSTOMER_TERM_SYNC:
                return zhxCustomerTermSync;
            case ZHX_CUSTOMER_SUB_TERM_SYNC:
                return zhxCustomerSubTermSync;
            case ZHX_FUND_LOAN_SYNC:
                return zhxFundLoanSync;
            case ZHX_FUND_SUB_LOAN_SYNC:
                return zhxFundSubLoanSync;
            case ZHX_FUND_TERM_SYNC:
                return zhxFundTermSync;
            case ZHX_FUND_SUB_TERM_SYNC:
                return zhxFundSubTermSync;
            case ZHX_REPORT_ORDER_SYNC:
                return zhxLoanReportOrderSync;
            case ZHX_CUSTOMER_SUMMARY_REFRESH:
                return zhxCustomerSummaryDataRefresh;
            case ZHX_GUARANTEE_BANK_INFO_SYNC:
                return zhxGuaranteeBankInfoSync;
            case ZHX_REPAY_TIME_FIX:
                return zhxRepayTimeFix;
            case ZHX_FIX_OVERDUE_DAYS:
                return zhxFixOverdueDays;
            case ZHX_CUSTOMER_TERM_LOG_SYNC:
                return zhxCustomerTermLogSync;
            case ZHX_CUSTOMER_LOAN_LOG_SYNC:
                return zhxCustomerLoanLogSync;
            case ZHX_DELETE_BY_UID:
                return zhxDeleteByUid;
            case ZHX_FIX_BILL_NO:
                return zhxFixBillNo;
            case ZHX_FIX_ACCOUNT_NO:
                return zhxFixAccountNo;
            default:
                return null;
        }
    }

    /**
     * 执行方法
     *
     * @param scheduler
     * @param details
     * @param dataHandleService
     * @throws InterruptedException
     */
    private void handle(SchedulerExt scheduler, List<DataMigrateDetailDO> details, IDataHandleService dataHandleService) throws InterruptedException {
        if (CollectionUtils.isNotEmpty(details)) {
            for (DataMigrateDetailDO detail : details) {
                SchedulerUtils.scheduler(scheduler, detail, dataMigrateDetailDO -> dataDeal(dataHandleService, dataMigrateDetailDO));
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
     * @return
     */
    private List<DataMigrateDetailDO> queryNeedHandleData(DataBatchHandleExternalData externalData, TaskType taskType) {
        List<DataMigrateDetailDO> details = Lists.newArrayList();
        List<DataMigrateTaskDO> dataMigrateTasks = dataMigrateTaskService.queryDataMigrateTask(DataMigrateTaskStatus.SUCCESS, taskType);
        if (CollectionUtils.isNotEmpty(dataMigrateTasks)) {
            // 分区分页获取待处理的明细数据
            Integer limit = externalData.getLimit();
            Integer shardingTotal = externalData.getShardingTotal();
            Integer shardingItem = externalData.getShardingItem();
            List<Long> taskIds = dataMigrateTasks.stream().map(DataMigrateTaskDO::getId).distinct().collect(Collectors.toList());
            details = dataMigrateTaskService.queryDataMigrateDetail(taskIds, DataMigrateDetailStatus.INIT, shardingTotal, shardingItem, limit);
        }
        return details;
    }
}
