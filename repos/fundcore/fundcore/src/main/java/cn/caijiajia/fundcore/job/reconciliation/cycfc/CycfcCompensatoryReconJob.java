package cn.caijiajia.fundcore.job.reconciliation.cycfc;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.cycfc.CycfcCompensatoryService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xyxj.XyxjCompensatoryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 长银消金代偿对账 job
 */
@JobInfo(jobName = "cycfcCompensatoryReconJob")
public class CycfcCompensatoryReconJob extends FundcoreJobExecutor {
    @Autowired
    private CycfcCompensatoryService cycfcCompensatoryService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        cycfcCompensatoryService.executeInternal(DateUtils.dateToString(date, DateStyle.YYYYMMDD));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CYCFC.toString());
        return externalData;
    }
}
