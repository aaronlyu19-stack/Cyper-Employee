package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.FixOrderDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author zhangxin
 * @date 2019-12-22 15:43
 */
@JobInfo
public class RepayIncomeJob extends JobExecutor {


    @Autowired
    private FixOrderDataService fixOrderDataService;

    @Override
    public JobResult execute(String externalData) {
        fixOrderDataService.repayIncome();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
