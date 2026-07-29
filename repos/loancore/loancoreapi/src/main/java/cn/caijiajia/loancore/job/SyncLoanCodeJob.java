package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.type.PlatformEnum;
import cn.caijiajia.loancore.component.config.AppBizProperties;
import cn.caijiajia.loancore.component.task.LoanCodeSendTaskExecutor;
import cn.caijiajia.loancore.component.task.LoanLogSendTaskExecutor;
import cn.caijiajia.loancore.component.task.ZHXLoanCodeSendTaskExecutor;
import cn.caijiajia.loancore.component.task.ZHXLoanLogSendTaskExecutor;
import cn.caijiajia.loancore.component.task.base.ShardingTaskBo;
import cn.caijiajia.loancore.component.task.base.ShardingTaskExecutor;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

/**
 * 推送账务码任务
 */
@JobInfo(jobName = "syncLoanCodeJob")
public class SyncLoanCodeJob extends BaseSyncStandingBook<LoanCodeDO>  {

    @Autowired
    private AppBizProperties appBizProperties;

    @Autowired
    private LoanCodeSendTaskExecutor loanCodeSendTaskExecutor;

    @Autowired
    private ZHXLoanCodeSendTaskExecutor zhxLoanCodeSendTaskExecutor;

    @Override
    public JobResult execute(String externalData) {
        final ShardingTaskBo shardingTaskBo = JSON.parseObject(externalData,ShardingTaskBo.class);
        this.getExecutor().execute(shardingTaskBo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    public ShardingTaskExecutor<LoanCodeDO> getShardingTaskExecutor() {
        return getExecutor();
    }

    /**
     * 获取执行器
     *
     * @return 执行器
     */
    private ShardingTaskExecutor<LoanCodeDO> getExecutor() {
        if (appBizProperties.getStandingBookPlatform().equals(PlatformEnum.ZHONGHEXIN.name())) {
            return zhxLoanCodeSendTaskExecutor;
        }
        return loanCodeSendTaskExecutor;
    }
}
