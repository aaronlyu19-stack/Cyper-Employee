package cn.caijiajia.fundcore.job.lpr.msfund;

import cn.caijiajia.fundcore.job.lpr.QueryLPRInfoJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 蒙商LPR信息
 *
 * @author GengZhuozhuo
 * @date 2022-07-26
 */
@JobInfo(jobName = "msfundQueryLPRInfoJob")
public class MsfundQueryLPRInfoJob extends QueryLPRInfoJob {


    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MSFUND.name());
        return externalData;
    }
}
