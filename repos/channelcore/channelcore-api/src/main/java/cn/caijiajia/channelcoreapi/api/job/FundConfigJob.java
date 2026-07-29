package cn.caijiajia.channelcoreapi.api.job;

import cn.caijiajia.channelcoreapi.service.fund.FundConfigService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 资金配置缓存刷新任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/27
 */
@JobInfo
public class FundConfigJob extends JobExecutor {

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public JobResult execute(String externalData) {
        fundConfigService.refreshChannelAssetBank();
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
