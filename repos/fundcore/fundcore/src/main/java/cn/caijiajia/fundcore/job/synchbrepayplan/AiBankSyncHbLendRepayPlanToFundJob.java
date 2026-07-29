package cn.caijiajia.fundcore.job.synchbrepayplan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 百信同步对客还款计划给资方
 */
@JobInfo(jobName = "aibankSyncHbLendRepayPlanJob")
public class AiBankSyncHbLendRepayPlanToFundJob extends SyncHbLendRepayPlanToFundJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        return externalData;
    }
}
