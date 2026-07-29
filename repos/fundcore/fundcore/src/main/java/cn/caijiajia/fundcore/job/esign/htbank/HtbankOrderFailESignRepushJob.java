package cn.caijiajia.fundcore.job.esign.htbank;

import cn.caijiajia.fundcore.job.esign.OrderFailESignRePushJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/***
 * 华通协议重新推送esign
 */
@JobInfo(jobName = "htbankOrderFailESignRepushJob")
public class HtbankOrderFailESignRepushJob extends OrderFailESignRePushJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
