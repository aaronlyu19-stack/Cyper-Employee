package cn.caijiajia.fundcore.job.lpr.lanhaibank;

import cn.caijiajia.fundcore.job.lpr.QueryLPRInfoJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 蓝海银行解析lpr文件，保存LPR信息
 *
 * @author wuhw
 * @date 2022-04-25
 */
@JobInfo(jobName = "lanhaibankQueryLPRInfoJob")
public class LanHaiBankQueryLPRInfoJob extends QueryLPRInfoJob {
    /**
     * 设置动态数据源路由Key为SYXJ
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.LANHAIBANK.name());
        return externalData;
    }
}
