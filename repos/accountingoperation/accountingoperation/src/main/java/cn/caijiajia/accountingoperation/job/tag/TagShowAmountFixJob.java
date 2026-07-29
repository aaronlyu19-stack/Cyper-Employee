package cn.caijiajia.accountingoperation.job.tag;

import cn.caijiajia.accountingoperation.service.TagShowAmountFixService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


@Slf4j
@JobInfo
public class TagShowAmountFixJob extends JobExecutor {

    @Autowired
    private TagShowAmountFixService tagShowAmountFixService;

    @Override
    public JobResult execute(String externalData) {
        tagShowAmountFixService.tagShowAmountFix(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
