package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.lend.CleanDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author shehong
 * @date 2019/12/17
 */
@Slf4j
@JobInfo(jobName = "cleanLendConfirmRecordJob")
public class CleanLendConfirmRecordJob extends JobExecutor {

    @Autowired
    private CleanDataService cleanDataService;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String s) {
        Integer intervalDays = configs.getCleanLendConfirmRecordIntervalDays();
        Integer batchDeleteSize = configs.getBatchDeleteSize();
        try {
            cleanDataService.deleteLendConfirmRecords(intervalDays,batchDeleteSize);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute cleanLendConfirmRecordJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
