package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.repay.BatchRepayService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;
@JobInfo
public class FuminRepayJob extends FundcoreJobExecutor{
    @Autowired
    private BatchRepayService batchRepayService;

    @Override
    protected void executeInternal(String externalData) {
        batchRepayService.run(externalData);
    }
}
