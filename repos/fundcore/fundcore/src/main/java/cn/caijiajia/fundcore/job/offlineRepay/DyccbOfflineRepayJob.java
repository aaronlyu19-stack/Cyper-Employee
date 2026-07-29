package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.config.job.DyccbJobActive;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 因提前还款，没有同步给资方的分期，配置了该job以后，会在还款日当天凌晨将未同步的分期同步给资方
 */
@Slf4j
@DyccbJobActive
@JobInfo(jobName = "dyccbOfflineRepayJob")
public class DyccbOfflineRepayJob extends XishbankOfflineRepayJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYCCB.toString());
        return externalData;
    }
}
