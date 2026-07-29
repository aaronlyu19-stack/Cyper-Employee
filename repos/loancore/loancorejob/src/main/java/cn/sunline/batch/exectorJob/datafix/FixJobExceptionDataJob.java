package cn.sunline.batch.exectorJob.datafix;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.cls.own.batch.datafix.FixJobExceptionDataService;
import cn.sunline.cls.own.batch.datafix.confplus.BatchJobFixConfig;
import cn.sunline.common.exception.ProcessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 1.修复job执行的异常数据，以便job继续执行
 */
@JobInfo(jobName = "fixJobExceptionDataJob")
public class FixJobExceptionDataJob extends JobExecutor {
    private static final Logger log = LoggerFactory.getLogger(FixJobExceptionDataJob.class);

    @Autowired
    private FixJobExceptionDataService fixJobExceptionDataService;

    @Autowired
    private RKbBatchInst rKbBatchInst;

    @Autowired
    private BatchJobFixConfig batchJobFixConfig;
    @Override
    public JobResult execute(String externalData) {
        try {
            KbBatchInst kbBatchInst = queryKbBatchInst();
            fixJobExceptionDataService.fixLedgerJob(kbBatchInst.getJobStatus(), kbBatchInst.getBatchInstId(), kbBatchInst.getUpdatedAt());
        } catch (Exception e) {
            log.error("FixJobExceptionDataJob error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private KbBatchInst queryKbBatchInst(){
        return rKbBatchInst.findById(Long.valueOf(batchJobFixConfig.getBatchJobFixInstanceId()))
                .orElseThrow(new ProcessException("批量实例不存在"));
    }
}
