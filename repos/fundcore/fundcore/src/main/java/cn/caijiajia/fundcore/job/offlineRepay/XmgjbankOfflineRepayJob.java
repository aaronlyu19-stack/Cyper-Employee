package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.config.job.XmgjBankJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xmgj.XmgjbankOfflineRepayService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 厦门国际线下提前还款，hold住，还款日当天推送还款业务流给资方
 */
@Slf4j
@XmgjBankJobActive
@JobInfo(jobName = "xmgjbankOfflineRepayJob")
public class XmgjbankOfflineRepayJob extends FundcoreJobExecutor {
    @Autowired
    private XmgjbankOfflineRepayService xmgjbankOfflineRepayService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> xmgjbankOfflineRepayService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XMGJBANK.toString());
        return externalData;
    }
}
