package cn.caijiajia.fundcore.job.lpr.zjrcbank;

import cn.caijiajia.fundcore.job.lpr.QueryLPRInfoJob;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 *
 * 可以公用，外部参 数改成资方bank
 * Created by huangshimin on 2019-11-07.
 */
@JobInfo(jobName = "zjrcBankQueryLPRRateJob")
public class ZjrcBankQueryLPRInfoJob extends QueryLPRInfoJob {

//    /**
//     * 设置动态数据源路由Key为AIBANK
//     *
//     * @param externalData
//     * @return
//     */
//    @Override
//    protected String analysisDbKey(String externalData) {
//        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZJRCBANK.name());
//        return externalData;
//    }
}
