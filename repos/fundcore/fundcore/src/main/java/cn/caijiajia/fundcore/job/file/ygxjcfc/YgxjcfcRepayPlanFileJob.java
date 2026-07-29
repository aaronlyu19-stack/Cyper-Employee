package cn.caijiajia.fundcore.job.file.ygxjcfc;

import cn.caijiajia.fundcore.job.repayPlan.AbstractBatchPlanSyncJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 阳光消金，获取还款计划
 * Created by huangshimin on 2021-04-22.
 */
@JobInfo
public class YgxjcfcRepayPlanFileJob extends AbstractBatchPlanSyncJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YGXJCFC.name());
        return externalData;
    }
}
