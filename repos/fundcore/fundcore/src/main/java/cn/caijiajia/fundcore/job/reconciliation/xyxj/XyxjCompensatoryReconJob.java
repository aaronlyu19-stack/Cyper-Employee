package cn.caijiajia.fundcore.job.reconciliation.xyxj;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.czbank.CzbankCompensatoryService;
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
 * 兴业消金代偿对账 job
 */
@JobInfo(jobName = "xyxjCompensatoryReconJob")
public class XyxjCompensatoryReconJob extends FundcoreJobExecutor {

    @Autowired
    private XyxjCompensatoryService xyxjCompensatoryService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        xyxjCompensatoryService.executeInternal(DateUtils.dateToString(date, DateStyle.YYYYMMDD));
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XYXJ.toString());
        return externalData;
    }


}
