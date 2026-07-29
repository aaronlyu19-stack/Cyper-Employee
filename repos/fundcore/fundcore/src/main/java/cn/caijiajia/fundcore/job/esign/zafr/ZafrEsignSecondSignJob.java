package cn.caijiajia.fundcore.job.esign.zafr;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 众安协议回灌job
 */
@JobInfo(jobName = "zafrEsignSecondSignJob")
public class ZafrEsignSecondSignJob extends ESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZAFR.name());
        return externalData;
    }
}
