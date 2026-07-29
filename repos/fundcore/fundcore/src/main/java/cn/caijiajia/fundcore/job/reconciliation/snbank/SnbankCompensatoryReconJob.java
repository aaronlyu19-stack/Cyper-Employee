package cn.caijiajia.fundcore.job.reconciliation.snbank;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.snbank.SnbankCompensatoryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 苏宁银行代偿对账 job
 *
 * @author liuchenglong
 * @date 2022/03/31/4:13 下午
 */
@JobInfo(jobName = "snbankCompensatoryReconJob")
public class SnbankCompensatoryReconJob extends FundcoreJobExecutor {

    @Autowired
    private SnbankCompensatoryService snbankCompensatoryService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        snbankCompensatoryService.executeInternal(DateUtils.dateToString(date, DateStyle.YYYYMMDD));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SNBANK.toString());
        return externalData;
    }


}
