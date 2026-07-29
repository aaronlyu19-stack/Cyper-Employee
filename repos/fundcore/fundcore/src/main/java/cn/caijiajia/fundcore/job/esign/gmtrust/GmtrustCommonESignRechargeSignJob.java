package cn.caijiajia.fundcore.job.esign.gmtrust;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * @author liuhai
 * @Date : 2022/8/24
 */
@JobInfo(jobName = "gmtrustCommonESignRechargeSignJob")
public class GmtrustCommonESignRechargeSignJob extends CommonESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.GMTRUST.name());
        return externalData;
    }
}
