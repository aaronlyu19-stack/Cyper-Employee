package cn.caijiajia.fundcore.job.reconciliation.syxj;

import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JobInfo(jobName = "syxjLendReconJob")
public class SyxjLendReconJob  extends LendReconJob {
    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SYXJ.name());
        return externalData;
    }
}
