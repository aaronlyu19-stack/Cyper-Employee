package cn.caijiajia.fundcore.job.esign.xishbank;

import cn.caijiajia.fundcore.config.job.XishbankJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 锡商银行协议回灌
 *
 **/
@XishbankJobActive
@JobInfo(jobName = "xishbankESignSecondSignJob")
public class XishbankESignSecondSignJob extends ESignRechargeSignJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHBANK.name());
        return externalData;
    }
}
