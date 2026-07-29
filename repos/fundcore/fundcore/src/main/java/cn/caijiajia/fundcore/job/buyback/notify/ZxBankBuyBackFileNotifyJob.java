package cn.caijiajia.fundcore.job.buyback.notify;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.lpr.zyxjbank.ZyxjBankLPRInfoService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 振兴回购还款文件通知资方
 *
 * @author GengZhuozhuo
 * @date 2022-02-23
 */
@JobInfo(jobName = "zxBankBuyBackFileNotifyJob")
public class ZxBankBuyBackFileNotifyJob extends FundcoreJobExecutor {

    @Autowired
    private ZxbankBuyBackFileNotifyService zxbankBuyBackFileNotifyService;


    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        zxbankBuyBackFileNotifyService.executeJob(ReconciliationConstant.BUY_BACK, date);

        zxbankBuyBackFileNotifyService.executeJob(ReconciliationConstant.BUY_BACK_SUM, date);

    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZXBANK.name());
        return externalData;
    }
}
