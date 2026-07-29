package cn.caijiajia.fundcore.job.esign.htbank;

import cn.caijiajia.fundcore.job.esign.ESignRePushJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/***
 * 华通协议重新推送esign
 */
@JobInfo(jobName = "htbankESignRepushJob")
public class HtbankESignRepushJob extends ESignRePushJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
