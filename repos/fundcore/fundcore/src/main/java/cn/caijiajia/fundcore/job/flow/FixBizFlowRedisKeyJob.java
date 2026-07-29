package cn.caijiajia.fundcore.job.flow;

import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 通过job修复卡running或者error的业务流
 *
 * Created by huangshimin on 2021-09-27.
 */
@JobInfo
public class FixBizFlowRedisKeyJob extends JobExecutor {

    @Autowired
    private RedisSerivce redisService;

    @Override
    public JobResult execute(String externalData) {
        redisService.delete(externalData.split(","));

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
