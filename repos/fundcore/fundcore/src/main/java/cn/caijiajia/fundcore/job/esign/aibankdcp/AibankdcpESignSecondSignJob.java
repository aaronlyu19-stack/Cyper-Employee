package cn.caijiajia.fundcore.job.esign.aibankdcp;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * aibankdcp协议回灌
 **/
@JobInfo(jobName = "aibankdcpESignSecondSignJob")
public class AibankdcpESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为AIBANKDCP
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANKDCP.name());
        return externalData;
    }
}
