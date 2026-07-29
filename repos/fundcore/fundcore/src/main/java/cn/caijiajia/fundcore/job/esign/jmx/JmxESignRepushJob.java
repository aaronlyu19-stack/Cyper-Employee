package cn.caijiajia.fundcore.job.esign.jmx;

import cn.caijiajia.fundcore.job.esign.ESignRePushJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 金美信合同重新推送
 *
 * @Author wangjingyuan
 * @Date 2019-07-08 18:09
 * @Version 1.0
 **/
@JobInfo(jobName = "jmxESignRepushJob")
public class JmxESignRepushJob extends ESignRePushJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.JMX.name());
        return externalData;
    }
}
