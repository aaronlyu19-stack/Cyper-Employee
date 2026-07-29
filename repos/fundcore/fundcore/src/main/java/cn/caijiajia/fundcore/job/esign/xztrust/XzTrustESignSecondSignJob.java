package cn.caijiajia.fundcore.job.esign.xztrust;

import cn.caijiajia.fundcore.config.job.SrcbankJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 西藏信托协议回灌
 *
 **/
@SrcbankJobActive
@JobInfo(jobName = "xztrustESignSecondSignJob")
public class XzTrustESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为XZTRUST
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XZTRUST.name());
        return externalData;
    }
}
