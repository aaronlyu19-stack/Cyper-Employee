package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 亿联还款计划同步
 *
 * @Author wangjingyuan
 * @Date 2020/5/27 6:37 下午
 * @Version 1.0
 **/
@JobInfo(jobName = "yillionBatchPlanSyncJob")
public class YillionBatchPlanSyncJob extends AbstractBatchPlanSyncJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        return externalData;
    }
}
