package cn.caijiajia.fundcore.job.esign.syxj;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 盛银协议回灌job
 */
@JobInfo(jobName = "syxjEsignSecondSignJob")
public class SyxjEsignSecondSignJob extends ESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SYXJ.name());
        return externalData;
    }
}
