package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayRecoveryLimitService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * ao恢复额度问题数据修复
 */
@JobInfo
public class RecoveryLimitFixJob extends JobExecutor {
    @Autowired
    private OfflineRepayRecoveryLimitService recoveryLimitService;

    @Override
    public JobResult execute(String externalData) {
        recoveryLimitService.recoveryLimitFix(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
