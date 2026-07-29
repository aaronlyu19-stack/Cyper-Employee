package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.accountadjust.ManualAccountAdjustService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * date 2019/12/4
 * time 下午2:03
 *
 * @author lilongsheng
 */
@Slf4j
@JobInfo
public class ManualAccountAdjustJob extends JobExecutor {
    @Autowired
    ManualAccountAdjustService manualAccountAdjustService;

    @Override
    public JobResult execute(String externalData) {
        manualAccountAdjustService.manualAdjust(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}