package cn.caijiajia.fundcore.job.contract.dybank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "dybankCommonEsignRechargeSignJob")
public class DybankCommonEsignRechargeSignJob extends CommonESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYBANK.name());
        return externalData;
    }
}
