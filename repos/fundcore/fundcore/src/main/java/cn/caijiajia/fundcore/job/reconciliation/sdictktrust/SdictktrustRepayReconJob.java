package cn.caijiajia.fundcore.job.reconciliation.sdictktrust;

import cn.caijiajia.fundcore.job.reconciliation.RepayReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 国投还款对账
 */
@Slf4j
@JobInfo(jobName = "sdictktrustRepayReconJob")
public class SdictktrustRepayReconJob extends RepayReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SDICTKTRUST.name());
        return externalData;
    }
}