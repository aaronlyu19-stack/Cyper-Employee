package cn.caijiajia.accountingoperation.job.tag;

import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/1/15 17:55
 */
@Slf4j
@JobInfo
public class TagBatchPushRetryJob extends JobExecutor {

    @Autowired
    private TagBatchService tagBatchService;

    @Override
    public JobResult execute(String externalData) {
        log.info("tagBatchPushRetryJob开始执行处理逻辑，参数{}", externalData);
        tagBatchService.tagBatchPushRetry(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
