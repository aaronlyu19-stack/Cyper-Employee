package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by huangshimin on 2020-04-14.
 */
@JobInfo(jobName = "citiccfcFixSettleRateJob")
public class CiticcfcFixSettleRateJob extends FundcoreJobExecutor {


    @Autowired
    private CiticcfcFixSettleService citiccfcFixSettleService;

    @Override
    protected void executeInternal(String dataStr) {
        citiccfcFixSettleService.fixSettleInterest(dataStr);
    }


}
