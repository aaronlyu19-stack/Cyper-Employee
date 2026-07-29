package cn.caijiajia.fundcore.job.deduction;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 批扣对账
 *
 * @Author hubiao
 * @Date 2019-11-21 14:14
 * @Version 1.0
 **/
public abstract class FundBatchDeductionJob extends FundcoreJobExecutor {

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

        batchJobSynService.executeJob(ReconciliationConstant.TYPE_BATCH_DEDUCTION, date);
    }
}
