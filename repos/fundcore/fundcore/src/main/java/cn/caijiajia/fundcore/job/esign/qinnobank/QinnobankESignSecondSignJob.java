package cn.caijiajia.fundcore.job.esign.qinnobank;

import cn.caijiajia.fundcore.config.job.QinnobankJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 锡商银行协议回灌
 *
 **/
@QinnobankJobActive
@JobInfo(jobName = "qinnobankESignSecondSignJob")
public class QinnobankESignSecondSignJob extends ESignRechargeSignJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.QINNOBANK.name());
        return externalData;
    }
}
