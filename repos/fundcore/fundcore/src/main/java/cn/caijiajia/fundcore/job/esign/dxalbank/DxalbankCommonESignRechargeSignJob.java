package cn.caijiajia.fundcore.job.esign.dxalbank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "dxalbankCommonESignRechargeSignJob")
public class DxalbankCommonESignRechargeSignJob extends CommonESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DXALBANK.name());
        return externalData;
    }
}
