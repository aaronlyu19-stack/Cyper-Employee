package cn.caijiajia.fundcore.job.settleCert.hrbank;

import cn.caijiajia.fundcore.job.settleCert.SettleCertJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 青岛结清证明
 *
 * @author machi
 */
@JobInfo(jobName = "hrbankSettleCertJob")
public class HrbankSettleCertJob extends SettleCertJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HRBANK.name());
        return externalData;
    }
}
