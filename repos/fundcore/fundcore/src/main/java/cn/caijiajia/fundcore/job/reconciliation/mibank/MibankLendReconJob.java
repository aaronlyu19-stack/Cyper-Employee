package cn.caijiajia.fundcore.job.reconciliation.mibank;

import cn.caijiajia.fundcore.config.job.MibankJobActive;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 众邦放款对账
 *
 * @Author wangjingyuan
 * @Date 2019-07-30 14:05
 * @Version 1.0
 **/
@Slf4j
@MibankJobActive
@JobInfo(jobName = "mibankLendReconJob")
public class MibankLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MIBANK.name());
        return externalData;
    }

}
