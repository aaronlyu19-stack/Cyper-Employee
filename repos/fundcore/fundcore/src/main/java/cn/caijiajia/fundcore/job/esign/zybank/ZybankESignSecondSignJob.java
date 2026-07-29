package cn.caijiajia.fundcore.job.esign.zybank;

import cn.caijiajia.fundcore.config.job.SrcbankJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 中原银行协议回灌
 *
 **/
@SrcbankJobActive
@JobInfo(jobName = "zybankESignSecondSignJob")
public class ZybankESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为ZYBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYBANK.name());
        return externalData;
    }
}
