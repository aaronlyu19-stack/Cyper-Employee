package cn.caijiajia.fundcore.job.repayPlan.lightFundStagePlan;

import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.LightFundStagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * Created by huangshimin on 2021-01-28.
 */
//@AutoGenerate(autoDateSource = true)
@JobInfo(jobName = "autoLightFundStagePlanJob")
public class AutoLightFundStagePlanJob extends FundcoreJobExecutor {

    @Autowired
    private LightFundStagePlanService lightFundStagePlanService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        lightFundStagePlanService.run(date, "repayPlan");
    }
}
