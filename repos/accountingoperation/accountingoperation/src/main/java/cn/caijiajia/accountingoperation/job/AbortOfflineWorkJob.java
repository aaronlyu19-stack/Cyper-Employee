package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.offlinerepay.AbortOfflineWorkService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo
public class AbortOfflineWorkJob extends JobExecutor {

    @Autowired
    private AbortOfflineWorkService abortOfflineWorkService;

    @Override
    public JobResult execute(String workOrderNos) {
//       格式： ******，******
        abortOfflineWorkService.abortOfflineWrok(workOrderNos);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
