package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.FundStandardOfflineRepayService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * 稠州银行提前还款hold账，重新推送信息流job
 * 因提前还款，没有同步给资方的分期，配置了该job以后，会在还款日当天凌晨将未同步的分期同步给资方
 *
 * @author liuchenglong
 * @date 2022/01/04 下午3:09
 */
@JobInfo(jobName = "czBankOfflineRepayRePushJob")
public class CzBankOfflineRepayRePushJob extends FundcoreJobExecutor {

    @Autowired
    private FundStandardOfflineRepayService fundStandardOfflineRepayService;

    @Override
    protected void executeInternal(String externalData) {
        Date parseDate = DateUtils.handleExternalData(externalData);
        Optional.ofNullable(parseDate).ifPresent(date -> fundStandardOfflineRepayService.execute(date));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CZBANK.toString());
        return externalData;
    }
}
