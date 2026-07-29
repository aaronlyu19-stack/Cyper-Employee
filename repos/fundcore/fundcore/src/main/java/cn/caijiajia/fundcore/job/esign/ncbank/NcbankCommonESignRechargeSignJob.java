package cn.caijiajia.fundcore.job.esign.ncbank;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 宁波通商银行协议回灌job
 */
@JobInfo(jobName = "ncbankCommonESignRechargeSignJob")
public class NcbankCommonESignRechargeSignJob extends CommonESignRechargeSignJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NCBANK.name());
        return externalData;
    }
}
