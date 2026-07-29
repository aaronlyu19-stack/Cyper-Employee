package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.cls.own.batch.logmonitor.CutDayAutoFixService;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.exception.ProcessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Collections;

/**
 * 日切重试Job
 *
 *
 * @author wangzhicheng
 **/
@JobInfo(jobName = "cutDayFixJob")
public class CutDayFixJob extends JobExecutor {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private RKbBatchInst rkbBatchInst;

    @Autowired
    private OperationService operatorService;

    @Autowired
    private CutDayAutoFixService cutDayAutoFixService;

    private static final String CLS_DAILY_INST_ID = "1";

    private static final String FIX_JOB_STATUS = "fixJobStatus";

    private static final String RETRY_BATCH = "retryBatch";

    @Override
    public JobResult execute(String externalData) {
        try {
            KbBatchInst inst = queryKbBatchInst();
            if (externalData.contains(FIX_JOB_STATUS)){
                cutDayAutoFixService.fixDailyJobStatus(inst.getJobExecutionId(), inst.getBatchInstId());
            }
            // 日切Job重试
            if (externalData.contains(RETRY_BATCH)){
                runDailyJob();
            }
        } catch (Exception e) {
            logger.error("cutDayFixJob error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 日切执行
     */
    private void runDailyJob(){
        KC.threadLocal.setUserId(Constants.USER_ID);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        operatorService.startBatch(Collections.singletonList(CLS_DAILY_INST_ID));
    }

    /**
     * 查询日切实例
     *
     * @return 日切实例
     */
    private KbBatchInst queryKbBatchInst(){
        return rkbBatchInst.findById(Long.valueOf(CLS_DAILY_INST_ID))
                .orElseThrow(new ProcessException("批量实例不存在"));


    }
}
