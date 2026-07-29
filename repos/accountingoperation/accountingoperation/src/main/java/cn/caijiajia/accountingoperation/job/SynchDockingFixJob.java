package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.SynchDockingFixService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo
public class SynchDockingFixJob extends JobExecutor {

    @Autowired
    private SynchDockingFixService synchDockingFixService;

    @Override
    public JobResult execute(String externalData) {
        synchDockingFixService.synchDockingFix(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
