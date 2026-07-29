package cn.caijiajia.fundcore.job.esign.bqd;

import cn.caijiajia.fundcore.job.esign.EsignRechargeSignNewJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "bqdBankESignSecondSignNewJob")
public class BqdBankESignSecondSignNewJob extends EsignRechargeSignNewJob {

    /**
     * 设置动态数据源路由Key为BQDBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.BQDBANK.name());
        return externalData;
    }
}