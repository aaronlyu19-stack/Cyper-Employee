package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.fundcore.service.fundcore.esign.fix.ContractReUploadFileGwHandler;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;

import javax.annotation.Resource;

@Slf4j
@JobInfo(jobName = "contractReUploadFileGwJob")
public class ContractReUploadFileGwJob extends JobExecutor {

    @Autowired
    private ContractReUploadFileGwHandler contractReUploadFileGwHandler;
    @Resource
    protected TaskExecutor taskExecutor;

    @Override
    public JobResult execute(String externalData) {
        taskExecutor.execute(() -> {
            contractReUploadFileGwHandler.asyncHandleData(externalData);
        });
        log.info("重推协议到文件网关，已启用执行异步任务");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
