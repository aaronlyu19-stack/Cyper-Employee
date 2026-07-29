package cn.caijiajia.accountingoperation.job.standingbook;

import cn.caijiajia.accountingoperation.service.standingbook.ChargeTransService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @program: accountingoperation-parent
 * @description: 转收入job
 * @author: moruihai
 * @create: 2021-07-13 16:00
 **/
@JobInfo
public class ChargeUpOutTableJob extends JobExecutor {

    @Autowired
    private ChargeTransService chargeTransService;

    @Override
    public JobResult execute(String externalData) {
        chargeTransService.addReIncomeTag();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
