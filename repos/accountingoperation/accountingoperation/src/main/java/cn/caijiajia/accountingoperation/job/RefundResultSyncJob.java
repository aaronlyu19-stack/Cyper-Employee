package cn.caijiajia.accountingoperation.job;


import cn.caijiajia.accountingoperation.service.RefundService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class RefundResultSyncJob extends JobExecutor {

    @Autowired
    private RefundService refundService;

    @Override
    public JobResult execute(String externalData) {
        refundService.syncPaymentResult();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
