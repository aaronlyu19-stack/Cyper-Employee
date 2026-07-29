package cn.caijiajia.fundcore.job.esign.citiccfc;

import cn.caijiajia.fundcore.config.job.CiticcfcJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2019-07-17.
 */
@CiticcfcJobActive
@JobInfo(jobName = "citiccfcESignSecondSignJob")
public class CiticcfcESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为CITICCFC
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CITICCFC.name());
        return externalData;
    }
}
