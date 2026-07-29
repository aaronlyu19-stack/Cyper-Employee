package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.PipelineCommonService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by chenjiongqiang on 2017/8/10.
 */
@JobInfo(jobName = "loanPipelineRetryJob")
public class PipelineRetryJob extends JobExecutor {

    @Autowired
    private PipelineCommonService pipelineCommonService;

    @Override
    public JobResult execute(String externalData) {
        pipelineCommonService.retryTask();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
