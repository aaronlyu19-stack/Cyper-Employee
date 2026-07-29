package cn.caijiajia.fundcore.job.reconciliation.dyccb;

import cn.caijiajia.fundcore.config.job.DyccbJobActive;
import cn.caijiajia.fundcore.job.reconciliation.xishbank.XishbankCompensatoryReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 东营代偿对账
 **/
@Slf4j
@DyccbJobActive
@JobInfo(jobName = "dyccbCompensatoryReconJob")
public class DyccbCompensatoryReconJob extends XishbankCompensatoryReconJob {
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
