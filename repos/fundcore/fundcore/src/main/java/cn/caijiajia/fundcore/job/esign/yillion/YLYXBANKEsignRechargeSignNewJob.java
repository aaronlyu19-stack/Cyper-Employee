package cn.caijiajia.fundcore.job.esign.yillion;

import cn.caijiajia.fundcore.job.esign.EsignRechargeSignNewJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 亿联有限兜底合同回灌job
 **/
@JobInfo(jobName = "ylyxbankEsignRechargeSignNewJob")
public class YLYXBANKEsignRechargeSignNewJob extends EsignRechargeSignNewJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YLYXBANK.name());
        return externalData;
    }
}
