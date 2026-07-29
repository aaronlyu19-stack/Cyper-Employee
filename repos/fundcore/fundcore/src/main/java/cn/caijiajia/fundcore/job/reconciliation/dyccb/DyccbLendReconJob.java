package cn.caijiajia.fundcore.job.reconciliation.dyccb;

import cn.caijiajia.fundcore.config.job.DyccbJobActive;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 锡商银行放款对账
 **/
@DyccbJobActive
@JobInfo(jobName = "dyccbLendReconJob")
public class DyccbLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYCCB.name());
        return externalData;
    }

}
