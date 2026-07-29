package cn.caijiajia.fundcore.job.esign.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRePushJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 光大信托合同重新推送
 *
 * @Author wangjingyuan
 * @Date 2019-07-08 18:09
 * @Version 1.0
 **/
@CebTrustJobActive
@JobInfo(jobName = "cebTrustESignRepushJob")
public class CebTrustESignRepushJob extends ESignRePushJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CEBTRUST.name());
        return externalData;
    }
}
