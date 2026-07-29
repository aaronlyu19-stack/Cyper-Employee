package cn.caijiajia.fundcore.job.reconciliation.zbbank;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbbank.ZbbankCompensatoryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 众邦回购对账（资方无代偿）
 */
@JobInfo(jobName = "zbbankCompensatoryReconJob")
public class ZbbankCompensatoryReconJob extends FundcoreJobExecutor {

    @Autowired
    private ZbbankCompensatoryService zbbankCompensatoryService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        zbbankCompensatoryService.executeInternal(DateUtils.dateToString(date, DateStyle.YYYYMMDD));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZBBANK.name());
        return externalData;
    }
}
