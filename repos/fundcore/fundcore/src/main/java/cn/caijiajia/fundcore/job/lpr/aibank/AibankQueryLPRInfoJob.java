package cn.caijiajia.fundcore.job.lpr.aibank;

import cn.caijiajia.fundcore.job.lpr.QueryLPRInfoJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 百信查询LPR信息
 *
 * @author GengZhuozhuo
 * @date 2019-10-15
 */
@JobInfo(jobName = "aibankQueryLPRInfoJob")
public class AibankQueryLPRInfoJob extends QueryLPRInfoJob {

    /**
     * 设置动态数据源路由Key为AIBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
        return externalData;
    }
}
