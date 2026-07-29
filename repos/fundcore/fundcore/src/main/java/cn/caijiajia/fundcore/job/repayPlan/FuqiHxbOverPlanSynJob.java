package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
@JobInfo
public class FuqiHxbOverPlanSynJob  extends FundcoreJobExecutor{
    @Autowired
    private BatchJobSynService batchJobSynService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        batchJobSynService.executeJob("over",date);
    }
}
