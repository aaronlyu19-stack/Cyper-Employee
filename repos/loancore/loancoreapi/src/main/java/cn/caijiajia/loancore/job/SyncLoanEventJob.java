package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.type.PlatformEnum;
import cn.caijiajia.loancore.component.config.AppBizProperties;
import cn.caijiajia.loancore.component.task.LoanLogSendTaskExecutor;
import cn.caijiajia.loancore.component.task.ZHXLoanLogSendTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 推送账务事件任务
 */
@JobInfo(jobName = "syncLoanEventJob")
public class SyncLoanEventJob extends BaseSyncStandingBook<LoanLogDO>   {

    @Autowired
    private AppBizProperties appBizProperties;

    @Autowired
    private LoanLogSendTaskExecutor loanLogSendTaskExecutor;

    @Autowired
    private ZHXLoanLogSendTaskExecutor zhxLoanLogSendTaskExecutor;

    @Override
    public JobResult execute(String externalData) {
        final ShardingTaskBo shardingTaskBo = JSON.parseObject(externalData, ShardingTaskBo.class);
        this.getExecutor().execute(shardingTaskBo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    public ShardingTaskExecutor<LoanLogDO> getShardingTaskExecutor() {
        return getExecutor();
    }

    /**
     * 获取执行器
     *
     * @return 执行器
     */
    private ShardingTaskExecutor<LoanLogDO> getExecutor() {
        if (appBizProperties.getStandingBookPlatform().equals(PlatformEnum.ZHONGHEXIN.name())) {
            return zhxLoanLogSendTaskExecutor;
        }
        return loanLogSendTaskExecutor;
    }
}
