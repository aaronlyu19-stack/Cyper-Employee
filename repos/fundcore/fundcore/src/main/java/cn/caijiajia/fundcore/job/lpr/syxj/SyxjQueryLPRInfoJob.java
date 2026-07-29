package cn.caijiajia.fundcore.job.lpr.syxj;

import cn.caijiajia.fundcore.job.lpr.QueryLPRInfoJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "syxjQueryLPRInfoJob")
public class SyxjQueryLPRInfoJob extends QueryLPRInfoJob {
    /**
     * 设置动态数据源路由Key为SYXJ
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SYXJ.name());
        return externalData;
    }
}
