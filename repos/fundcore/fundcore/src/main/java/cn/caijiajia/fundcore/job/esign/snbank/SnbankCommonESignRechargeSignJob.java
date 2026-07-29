package cn.caijiajia.fundcore.job.esign.snbank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "snbankCommonESignRechargeSignJob")
public class SnbankCommonESignRechargeSignJob extends CommonESignRechargeSignJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SNBANK.name());
        return externalData;
    }
}
