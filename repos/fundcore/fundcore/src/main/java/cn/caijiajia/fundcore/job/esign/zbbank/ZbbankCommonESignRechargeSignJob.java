package cn.caijiajia.fundcore.job.esign.zbbank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 众邦银行协议回灌job
 */
@JobInfo(jobName = "zbbankCommonESignRechargeSignJob")
public class ZbbankCommonESignRechargeSignJob extends CommonESignRechargeSignJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZBBANK.name());
        return externalData;
    }
}
