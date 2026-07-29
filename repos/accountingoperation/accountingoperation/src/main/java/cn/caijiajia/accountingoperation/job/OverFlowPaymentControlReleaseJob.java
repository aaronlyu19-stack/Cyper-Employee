package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 溢缴款管控释放
 */
@JobInfo
public class OverFlowPaymentControlReleaseJob extends JobExecutor {

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Override
    public JobResult execute(String externalData) {
        overFlowPaymentService.releaseControlJob();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
