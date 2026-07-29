package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 快鱼逾期M2订单计划同步
 * <p>
 * date 2019/12/6
 * time 下午5:40
 *
 * @author lizhuang
 */
@Slf4j
@JobInfo
public class KyOrderPlanSyncJob extends JobExecutor {

    @Autowired
    private TagBatchService tagBatchService;

    @Override
    public JobResult execute(String externalData) {

        tagBatchService.kyOrderPlanSync(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
