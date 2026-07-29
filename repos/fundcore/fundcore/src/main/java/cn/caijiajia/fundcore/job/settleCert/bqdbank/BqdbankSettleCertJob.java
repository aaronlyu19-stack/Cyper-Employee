package cn.caijiajia.fundcore.job.settleCert.bqdbank;

import cn.caijiajia.fundcore.job.settleCert.SettleCertJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 青岛结清证明
 *
 * @author machi
 */
@JobInfo(jobName = "bqdbankSettleCertJob")
public class BqdbankSettleCertJob extends SettleCertJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.BQDBANK.name());
        return externalData;
    }
}
