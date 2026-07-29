package cn.caijiajia.fundcore.job.esign.lanhaibank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "lanhaibankbankCommonESignRechargeSignJob")
public class LanHaiBankCommonESignRechargeSignJob extends CommonESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.LANHAIBANK.name());
        return externalData;
    }
}
