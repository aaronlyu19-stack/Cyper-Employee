package cn.caijiajia.accountingoperation.job.point;

import cn.caijiajia.accountingoperation.service.point.PointAdjustJobService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 积分调整job
 */
@Slf4j
@JobInfo(jobName = "pointAdjustJob")
public class PointAdjustJob extends JobExecutor {

    @Autowired
    private PointAdjustJobService pointAdjustJobService;

    @Override
    public JobResult execute(String externalData) {
        try {
            pointAdjustJobService.execute(externalData);
        } catch (Exception e) {
            log.error("PointAdjustJob补偿job处理异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
