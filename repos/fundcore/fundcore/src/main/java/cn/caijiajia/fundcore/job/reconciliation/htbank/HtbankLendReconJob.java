package cn.caijiajia.fundcore.job.reconciliation.htbank;

import cn.caijiajia.fundcore.config.job.HtbankJobActive;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 华通银行放款对账
 *
 * @Description:
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 14:51
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 14:51
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@HtbankJobActive
@JobInfo(jobName = "htbankLendReconJob")
public class HtbankLendReconJob extends LendReconJob {
    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
