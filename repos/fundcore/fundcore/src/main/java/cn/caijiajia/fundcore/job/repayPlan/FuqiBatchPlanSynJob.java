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

import static cn.caijiajia.fundcore.constant.BatchJobType.PLAN_BATCH_JOB_TYPE;

@JobInfo
public class FuqiBatchPlanSynJob extends FundcoreJobExecutor {
    @Autowired
    private BatchJobSynService batchJobSynService;

    @Override
    protected void executeInternal(String externalData) {
        Boolean uncheck = false;
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();


        if (StringUtils.isNotBlank(externalData)) {
            //如果不未努力了
            if (Boolean.valueOf(externalData)) {
                uncheck = true;
            } else {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            }
        }
        batchJobSynService.executeJobUncheck(PLAN_BATCH_JOB_TYPE, date, uncheck);
    }
}