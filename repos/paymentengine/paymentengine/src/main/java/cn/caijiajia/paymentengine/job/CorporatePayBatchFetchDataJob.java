package cn.caijiajia.paymentengine.job;

import cn.caijiajia.paymentengine.service.deposit.IDepositService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/05/29 10:01
 */
@JobInfo(jobName = "corporatePayFetchDataJob")
public class CorporatePayBatchFetchDataJob extends JobExecutor {

    @Autowired
    private IDepositService depositService;

    @Override
    public JobResult execute(String s) {
        depositService.handleCorporatePayCollectData();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
