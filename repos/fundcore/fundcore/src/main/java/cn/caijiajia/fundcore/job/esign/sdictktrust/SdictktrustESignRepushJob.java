package cn.caijiajia.fundcore.job.esign.sdictktrust;

import cn.caijiajia.fundcore.config.job.SdictktrustJobActive;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@SdictktrustJobActive
@JobInfo(jobName = "sdictktrustESignRepushJob")
public class SdictktrustESignRepushJob extends DKHTESignRePushJob {

    /**
     * 设置动态数据源路由Key为Sdictktrust
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SDICTKTRUST.name());
        return externalData;
    }
}
