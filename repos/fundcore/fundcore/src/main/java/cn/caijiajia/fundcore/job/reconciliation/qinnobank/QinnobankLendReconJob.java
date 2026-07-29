package cn.caijiajia.fundcore.job.reconciliation.qinnobank;

import cn.caijiajia.fundcore.config.job.QinnobankJobActive;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 锡商银行放款对账
 **/
@QinnobankJobActive
@JobInfo(jobName = "qinnobankLendReconJob")
public class QinnobankLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.QINNOBANK.name());
        return externalData;
    }

}
