package cn.caijiajia.fundcore.job.bybank.xishang.job;

import cn.caijiajia.fundcore.config.job.XishangJobActive;
import cn.caijiajia.fundcore.job.esign.EsignRechargeSignNewJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 锡商银行协议回灌
 *
 **/
@XishangJobActive
@JobInfo(jobName = "xishangESignSecondSignJob")
public class XishangESignSecondSignJob extends EsignRechargeSignNewJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHANG.name());
        return externalData;
    }
}
