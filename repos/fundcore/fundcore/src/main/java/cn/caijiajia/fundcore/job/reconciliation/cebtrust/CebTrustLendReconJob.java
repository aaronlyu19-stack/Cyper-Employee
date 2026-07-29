package cn.caijiajia.fundcore.job.reconciliation.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 光大信托放款对账Job
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 18:32
 * @Version 1.0
 **/
@Slf4j
@CebTrustJobActive
@JobInfo(jobName = "cebTrustLendReconJob")
public class CebTrustLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CEBTRUST.name());
        return externalData;
    }
}
