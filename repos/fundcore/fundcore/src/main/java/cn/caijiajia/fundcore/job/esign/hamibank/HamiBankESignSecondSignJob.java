package cn.caijiajia.fundcore.job.esign.hamibank;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2020-02-27.
 */
@JobInfo(jobName = "hamiBankESignSecondSignJob")
public class HamiBankESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为HAMIBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAMIBANK.name());
        return externalData;
    }
}