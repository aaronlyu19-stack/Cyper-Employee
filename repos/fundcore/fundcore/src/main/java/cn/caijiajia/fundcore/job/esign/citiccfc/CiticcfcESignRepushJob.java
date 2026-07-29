package cn.caijiajia.fundcore.job.esign.citiccfc;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2019-07-16.
 */
@JobInfo(jobName = "citiccfcESignRepushJob")
public class CiticcfcESignRepushJob extends ESignRechargeSignJob {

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
