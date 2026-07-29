package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 *
 *
 * @Author wangjingyuan
 * @Date 2019-10-19 14:14
 * @Version 1.0
 **/
@JobInfo
public class FuqiCebBatchPlanSynJob extends FuqiBatchPlanSynJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FUQICEB.name());
        return externalData;
    }
}
