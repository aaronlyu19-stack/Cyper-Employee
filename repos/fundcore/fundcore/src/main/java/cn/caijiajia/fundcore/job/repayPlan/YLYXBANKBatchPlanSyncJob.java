package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 亿联有限兜底还款计划同步
 */
@JobInfo(jobName = "ylyxbankBatchPlanSyncJob")
public class YLYXBANKBatchPlanSyncJob extends AbstractBatchPlanSyncJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YLYXBANK.name());
        return externalData;
    }
}
