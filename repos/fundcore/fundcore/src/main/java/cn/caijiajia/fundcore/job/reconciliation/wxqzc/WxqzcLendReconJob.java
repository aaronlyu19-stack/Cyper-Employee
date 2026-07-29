package cn.caijiajia.fundcore.job.reconciliation.wxqzc;

import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 维信放款对账job
 */
@Slf4j
@JobInfo(jobName = "wxqzcLendReconJob")
public class WxqzcLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.WXQZC.name());
        return externalData;
    }

}