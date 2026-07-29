package cn.caijiajia.accountingoperation.job;


import cn.caijiajia.accountingoperation.service.remittance.RemittanceService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class RetryRemittanceJob extends JobExecutor {

    @Autowired
    private RemittanceService remittanceService;

    @Override
    /**
     * exteraData格式
     * task,orderNo
     * REM***,BT***,BT***,BT***,****
     */
    public JobResult execute(String taskNo) {
        remittanceService.retryRemittance(taskNo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
