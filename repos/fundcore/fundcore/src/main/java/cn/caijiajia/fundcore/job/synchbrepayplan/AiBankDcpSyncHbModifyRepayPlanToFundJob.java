package cn.caijiajia.fundcore.job.synchbrepayplan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 百信DCP同步对客还款计划给资方
 */
@JobInfo(jobName = "aiBankDcpSyncHbModifyRepayPlanJob")
public class AiBankDcpSyncHbModifyRepayPlanToFundJob extends SyncHbModifyRepayPlanToFundJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANKDCP.name());
        return externalData;
    }
}
