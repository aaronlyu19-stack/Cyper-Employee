package cn.caijiajia.fundcore.job.esign.hrbank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.stereotype.Service;

/**
 * 华瑞银行协议回灌job
 */

@JobInfo(jobName = "hrBankCommonESignRechargeSignJob")
public class HrBankCommonESignRechargeSignJob extends CommonESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HRBANK.name());
        return externalData;
    }
}
