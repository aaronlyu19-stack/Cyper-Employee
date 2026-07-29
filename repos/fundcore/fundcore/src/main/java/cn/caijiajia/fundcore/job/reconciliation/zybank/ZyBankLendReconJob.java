package cn.caijiajia.fundcore.job.reconciliation.zybank;

import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 中原银行-放款对账文件JOB
 * 基于数禾标准接口文档的对账方式：资方 -> sftp -> S3
 *
 * /home/zybank/B001/${CURR_DATE#DATE:yyyyMMdd|-1}/zyBank-loanDetail-${CURR_DATE#DATE:yyyyMMdd|-1}.txt
 * Reconciliation_ZYBANK/loan/${CURR_DATE#DATE:yyyyMMdd|-1}
 *
 * @author Zack
 * @since 2020-09-04
 */
@Slf4j
@JobInfo(jobName = "zyBankLendReconJob")
public class ZyBankLendReconJob extends LendReconJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYBANK.name());
        return externalData;
    }
}
