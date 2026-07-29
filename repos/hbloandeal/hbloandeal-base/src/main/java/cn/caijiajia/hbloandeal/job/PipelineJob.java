package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.service.pipeline.PipelineService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 执行pipeline任务
 * Created by roderickwang on 2017/5/17.
 */
@JobInfo(jobName = "pipelineJob")
public class PipelineJob extends JobExecutor {

    @Autowired
    private PipelineService pipelineService;

    @Override
    public JobResult execute(String s) {
        pipelineService.retryTask();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
