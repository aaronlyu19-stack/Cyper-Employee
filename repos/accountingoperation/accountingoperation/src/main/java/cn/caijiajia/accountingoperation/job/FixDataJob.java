package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.FixLoanDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author yinjiaqi
 * @Date 2019/12/22 17:43
 */
@JobInfo
public class FixDataJob extends JobExecutor {

    @Autowired
    private FixLoanDataService fixLoanDataService;

    @Override
    public JobResult execute(String externalData) {
        fixLoanDataService.run(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
