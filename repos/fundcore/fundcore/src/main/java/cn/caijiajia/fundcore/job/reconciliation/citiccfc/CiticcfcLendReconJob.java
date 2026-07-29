package cn.caijiajia.fundcore.job.reconciliation.citiccfc;

import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Created by huangshimin on 2019-07-17.
 */
@Slf4j
@JobInfo(jobName = "citiccfcLendReconJob")
public class CiticcfcLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CITICCFC.name());
        return externalData;
    }
}
