package cn.caijiajia.fundcore.job.reconciliation.srcb;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.srcb.SrcbSupplementService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 上农补件job
 */
@Slf4j
@JobInfo(jobName = "srcbSupplementJob")
public class SrcbSupplementJob extends FundcoreJobExecutor {
    @Autowired
    private SrcbSupplementService srcbSupplementService;
    @Override
    protected void executeInternal(String externalData) {
        srcbSupplementService.execute(externalData);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.name());
        return externalData;
    }
}
