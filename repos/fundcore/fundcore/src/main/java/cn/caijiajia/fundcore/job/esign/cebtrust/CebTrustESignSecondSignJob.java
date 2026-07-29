package cn.caijiajia.fundcore.job.esign.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 光大信托合同回签
 *
 * @Author wangjingyuan
 * @Date 2019-07-08 16:24
 * @Version 1.0
 **/
@CebTrustJobActive
@JobInfo(jobName = "cebTrustESignSecondSignJob")
public class CebTrustESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为CEBTRUST
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CEBTRUST.name());
        return externalData;
    }
}
