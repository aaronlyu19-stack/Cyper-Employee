package cn.caijiajia.fundcore.job.esign.srcbank;

import cn.caijiajia.fundcore.config.job.SrcbankJobActive;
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
@SrcbankJobActive
@JobInfo(jobName = "srcbankESignSecondSignJob")
public class SrcbankESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为ZBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
        return externalData;
    }
}
