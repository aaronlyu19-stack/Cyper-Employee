package cn.caijiajia.fundcore.job.repayPlan;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

import static cn.caijiajia.fundcore.constant.BatchJobType.PLAN_BATCH_JOB_TYPE;

/**
 * 还款计划同步
 *
 * @Author wangjingyuan
 * @Date 2020/5/27 6:38 下午
 * @Version 1.0
 **/
public abstract class AbstractBatchPlanSyncJob extends FundcoreJobExecutor {

    @Autowired
    private BatchJobSynService batchJobSynService;

    @Override
    protected void executeInternal(String externalData) {
        Boolean uncheck = false;
        Date date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        if (StringUtils.isNotBlank(externalData)) {
            //如果设置了参数
            if (Boolean.valueOf(externalData)) {
                uncheck = true;
            } else {
                date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            }
        }
        batchJobSynService.executeJobUncheck(PLAN_BATCH_JOB_TYPE, date, uncheck);
    }

}
