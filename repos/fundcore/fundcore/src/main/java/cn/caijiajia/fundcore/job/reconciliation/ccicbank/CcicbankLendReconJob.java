package cn.caijiajia.fundcore.job.reconciliation.ccicbank;

import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 大地保险放款对账
 **/
@JobInfo(jobName = "ccicbankLendReconJob")
public class CcicbankLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CCICBANK.name());
        return externalData;
    }

}
