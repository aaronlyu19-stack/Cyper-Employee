package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

/**
 * @ClassName CheckAuditResultJob
 * @Author wangzhenbin
 * @Date 2019/6/19 6:58 PM
 * @Version 1.0
 **/
@JobInfo(jobName = "CheckAuditResultJob")
@Slf4j
public class CheckAuditResultJob extends JobExecutor {


    @Override
    public JobResult execute(String jobNo) {


        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
