package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.soldpayoff.SoldPayoffSyncService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 出让后结清任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/5
 */
@JobInfo(jobName = "soldPayoffJob")
public class SoldPayoffJob extends JobExecutor {

    @Autowired
    private SoldPayoffSyncService soldPayoffSyncService;

    @Override
    public JobResult execute(String externalData) {
        soldPayoffSyncService.soldPayoff(externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
