package cn.caijiajia.fundcore.job.esign.sdictktrust;

import cn.caijiajia.fundcore.config.job.SdictktrustJobActive;
import cn.caijiajia.fundcore.config.job.ZbankJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 众邦银行协议回灌
 *
 * @Author wangjingyuan
 * @Date 2019-07-29 11:05
 * @Version 1.0
 **/
@SdictktrustJobActive
@JobInfo(jobName = "sdictktrustESignSecondSignJob")
public class SdictktrustESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为ZBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SDICTKTRUST.name());
        return externalData;
    }
}
