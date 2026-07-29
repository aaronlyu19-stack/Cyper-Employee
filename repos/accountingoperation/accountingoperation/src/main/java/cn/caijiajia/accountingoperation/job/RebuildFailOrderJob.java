package cn.caijiajia.accountingoperation.job;


import cn.caijiajia.accountingoperation.service.RebuildFailOrderService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class RebuildFailOrderJob extends JobExecutor {

    @Autowired
    private RebuildFailOrderService rebuildFailOrderService;

    @Override
    public JobResult execute(String externalData) {
        rebuildFailOrderService.sendWorkOrder(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
