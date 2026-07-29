package cn.caijiajia.fundcore.job.reconciliation.ccicbank;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.BatchJobStatusKey;
import cn.caijiajia.fundcore.job.reconciliation.CompensatoryReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BatchJobStatusService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ccicbank.CcicbankCompensatoryReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 大地保险
 **/
@JobInfo(jobName = "ccicbankCompensatoryReconJob")
@Slf4j
public class CcicbankCompensatoryReconJob extends CompensatoryReconJob {

    @Autowired
    public CcicbankCompensatoryReconService ccicbankCompensatoryReconService;

    private final String JOB_STATUS = "DONE";
    @Autowired
    private BatchJobStatusService batchJobStatusService;

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CCICBANK.name());
        return externalData;
    }

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        List<BatchJobStatus> batchJobStatuses = batchJobStatusService.selectBatchLogByTypeAndStatusAndDate(ReconciliationConstant.TYPE_SYNC_STAGE_PLAN, date, JOB_STATUS, "date desc");
        if (CollectionUtils.isNotEmpty(batchJobStatuses)) {
            BatchJobStatusKey key = new BatchJobStatusKey(date, ReconciliationConstant.TYPE_COMPENSATE, DbKeyThreadlocalStore.getBankThreadLocal());
            BatchJobStatus batchJobStatus = batchJobStatusService.selectLastOneByPrimaryKey(key);
            try {
                if (canStart(batchJobStatus)) {
                    initBatchJobStatus(batchJobStatus, date, ReconciliationConstant.TYPE_COMPENSATE);
                    ccicbankCompensatoryReconService.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
                    updateStatus("DONE", date, ReconciliationConstant.TYPE_COMPENSATE);
                }
            } catch (Exception e) {
                log.warn("跑批任务出错", e);
                batchJobStatusService.deleteByPrimaryKey(key);
                throw new CjjServerException(e);
            }
        } else {
            log.warn("大地还款计划未回灌成功");
            throw new CjjClientException(ErrorResponse.JOB_EXECUTE_UNDO_CODE, ErrorResponse.JOB_EXECUTE_UNDO_MSG);
        }
    }

    private static boolean canStart(BatchJobStatus batchJobStatus) {
        return batchJobStatus == null;
    }

    public void updateStatus(String status, Date today, String type) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setDate(today);
        batchJobStatus.setJobType(type);
        batchJobStatus.setStatus(status);
        batchJobStatus.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        batchJobStatusService.updateByPrimaryKeySelective(batchJobStatus);
    }

    private BatchJobStatus initBatchJobStatus(BatchJobStatus batchJobStatus, Date today, String type) {
        if (batchJobStatus == null) {
            batchJobStatus = new BatchJobStatus();
            batchJobStatus.setDate(today);
            batchJobStatus.setStatus("RUNNING");
            batchJobStatus.setLastStartAt(new Date());
            batchJobStatus.setJobType(type);
            batchJobStatus.setMaxNo("0");
            batchJobStatus.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            batchJobStatusService.insertSelective(batchJobStatus);
        }
        return batchJobStatus;
    }

}
