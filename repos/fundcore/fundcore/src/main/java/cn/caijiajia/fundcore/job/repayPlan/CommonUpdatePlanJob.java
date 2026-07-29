package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.BatchPlanUpdateLoanService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;
@JobInfo
public class CommonUpdatePlanJob extends FundcoreJobExecutor {
    @Autowired
    private BatchPlanUpdateLoanService loanService;
    @Override
    protected void executeInternal(String externalData) {
        loanService.batchUpdate(DbKeyThreadlocalStore.getBankThreadLocal());
    }
}
