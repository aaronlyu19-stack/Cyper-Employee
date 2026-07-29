package cn.caijiajia.fundcore.job.deduction;

import cn.caijiajia.fundcore.config.job.MibankJobActive;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 小米批扣处理job
 *
 * @Author wangjingyuan
 * @Date 2019-07-30 14:05
 * @Version 1.0
 **/
@Slf4j
@MibankJobActive
@JobInfo(jobName = "mibankBatchDeductionReconJob")
public class MibankBatchDeductionReconJob extends FundBatchDeductionJob {


    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MIBANK.name());
        return externalData;
    }

}
