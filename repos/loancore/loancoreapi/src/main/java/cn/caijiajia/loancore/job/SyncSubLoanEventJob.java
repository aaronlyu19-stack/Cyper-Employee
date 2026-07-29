package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.component.task.SubLoanLogSendTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.dal.dao.domain.SubLoanLogDO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 子借据log发送job
 * @author zfl
 * @date 2025/5/22 16:15
 */
@Slf4j
@JobInfo(jobName = "syncSubLoanEventJob")
public class SyncSubLoanEventJob extends BaseSyncStandingBook<SubLoanLogDO> {

    @Autowired
    private SubLoanLogSendTaskExecutor subLoanLogSendTaskExecutor;


    @Override
    public ShardingTaskExecutor<SubLoanLogDO> getShardingTaskExecutor() {
        return subLoanLogSendTaskExecutor;
    }

    @Override
    public JobResult execute(String externalData) {
        final ShardingTaskBo shardingTaskBo = JSON.parseObject(externalData,ShardingTaskBo.class);
        subLoanLogSendTaskExecutor.execute(shardingTaskBo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
