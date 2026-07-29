package cn.caijiajia.fundcore.job.esign.snbank;

import cn.caijiajia.fundcore.config.job.SnbankJobActive;
import cn.caijiajia.fundcore.config.job.XishangJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xishang.XishangOfflineRepayPushService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;


@Slf4j
@SnbankJobActive
@JobInfo(jobName = "snbankLendReconJob")
public class SnbankLendReconJob extends FundcoreJobExecutor {

    @Autowired
    private SnbankLendReconService service;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        service.begin(date, ReconciliationConstant.TYPE_LEND);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SNBANK.toString());
        return externalData;
    }
}
