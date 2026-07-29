package cn.caijiajia.fundcore.job.settleCert.ajtrust;

import cn.caijiajia.fundcore.job.settleCert.SettleCertJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 爱建信托结清证明
 *
 * @author 滕俊杰
 */
@JobInfo(jobName = "ajtrustSettleCertJob")
public class AjtrustSettleCertJob extends SettleCertJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AJTRUST.name());
        return externalData;
    }
}
