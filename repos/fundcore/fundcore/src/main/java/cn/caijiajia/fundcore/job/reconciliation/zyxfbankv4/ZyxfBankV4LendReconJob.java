package cn.caijiajia.fundcore.job.reconciliation.zyxfbankv4;

import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JobInfo(jobName = "zyxfBankV4LendReconJob")
public class ZyxfBankV4LendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXFBANKV4.name());
        return externalData;
    }
}

