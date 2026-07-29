package cn.caijiajia.fundcore.job.esign.hrbbcf;


import cn.caijiajia.fundcore.job.esign.EsignRechargeSignNewJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "hrbbcfEsignRechargeSignNewJob")
public class HrbbcfEsignRechargeSignNewJob extends EsignRechargeSignNewJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HRBBCF.name());
        return externalData;
    }
}
