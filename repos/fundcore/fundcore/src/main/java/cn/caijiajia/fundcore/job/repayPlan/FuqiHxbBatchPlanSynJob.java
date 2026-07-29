package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo
public class FuqiHxbBatchPlanSynJob  extends FuqiBatchPlanSynJob{
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUQIHXB.name());
        return externalData;
    }
}
