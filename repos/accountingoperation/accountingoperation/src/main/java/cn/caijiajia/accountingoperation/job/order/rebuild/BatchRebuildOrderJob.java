package cn.caijiajia.accountingoperation.job.order.rebuild;

import cn.caijiajia.accountingoperation.service.order.rebuild.BatchOrderRebuildService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuyichao
 */
@JobInfo
public class BatchRebuildOrderJob extends JobExecutor {
    @Autowired
    private BatchOrderRebuildService batchOrderRebuildService;

    @Override
    public JobResult execute(String externalData) {
        batchOrderRebuildService.batchRebuildOrders(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
