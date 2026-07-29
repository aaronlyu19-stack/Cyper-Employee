package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.component.task.FundLoanCodeSendTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 推送台账账务码任务-资金账
 */
@JobInfo(jobName = "syncFundLoanCodeJob")
public class SyncFundLoanCodeJob extends BaseSyncStandingBook<LoanCodeDO>  {

    @Autowired
    private FundLoanCodeSendTaskExecutor fundLoanCodeSendTaskExecutor;

    @Override
    public JobResult execute(String externalData) {
        final ShardingTaskBo shardingTaskBo = JSON.parseObject(externalData,ShardingTaskBo.class);
        fundLoanCodeSendTaskExecutor.execute(shardingTaskBo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    public ShardingTaskExecutor<LoanCodeDO> getShardingTaskExecutor() {
        return fundLoanCodeSendTaskExecutor;
    }
}
