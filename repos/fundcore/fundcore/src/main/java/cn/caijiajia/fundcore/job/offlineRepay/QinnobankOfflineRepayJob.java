package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.config.job.QinnobankJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.qinno.QinnobankOfflineRepayService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 因提前还款，没有同步给资方的分期，配置了该job以后，会在还款日当天凌晨将未同步的分期同步给资方
 */
@Slf4j
@QinnobankJobActive
@JobInfo(jobName = "qinnobankOfflineRepayJob")
public class QinnobankOfflineRepayJob extends FundcoreJobExecutor {
    @Autowired
    private QinnobankOfflineRepayService qinnobankOfflineRepayService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> qinnobankOfflineRepayService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.QINNOBANK.toString());
        return externalData;
    }
}
