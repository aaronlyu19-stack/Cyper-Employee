package cn.caijiajia.accountingoperation.job;


import cn.caijiajia.accountingoperation.service.RefundBankEntrprisesJobService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 他人代还退款job
 */
@JobInfo
public class RefundBankEntrprisesJob extends JobExecutor {

    @Autowired
    private RefundBankEntrprisesJobService refundBankEntrprisesJobService;

    @Override
    public JobResult execute(String externalData) {
        refundBankEntrprisesJobService.syncRefund();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
