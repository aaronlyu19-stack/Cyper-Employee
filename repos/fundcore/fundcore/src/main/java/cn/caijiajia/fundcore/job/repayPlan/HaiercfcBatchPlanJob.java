package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2021-07-29.
 */
@JobInfo
public class HaiercfcBatchPlanJob extends AbstractBatchPlanSyncJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAIERCFC.name());
        return externalData;
    }
}
