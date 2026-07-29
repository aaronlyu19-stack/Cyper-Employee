package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "LendTransLogRebuildByOrderNoJob")
@Slf4j
public class LendTransLogRebuildByOrderNoJob extends JobExecutor {

    @Autowired
    private TransLogService transLogService;

    @Override
    public JobResult execute(String orderNos) {
        try {
            //根据订单重建或更新借款交易流水
            transLogService.lendTransLogRebuildByOrderNo(orderNos);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute RebuildTransLogByOrderNoJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
