package cn.caijiajia.fundcore.job.esign.aibank;

import cn.caijiajia.fundcore.job.esign.ESignRePushJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 百信银行合同重新推送
 *
 * @Author wangjingyuan
 * @Date 2019-07-08 18:09
 * @Version 1.0
 **/
@JobInfo(jobName = "aibankESignRepushJob")
public class AibankESignRepushJob extends ESignRePushJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        return externalData;
    }
}
