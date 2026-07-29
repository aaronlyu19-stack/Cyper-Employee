package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.service.common.contract.IContractService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2024/4/2 15:21
 */
@JobInfo
public class SyncChannelAssetBankJob extends JobExecutor {

    @Autowired
    private IContractService contractService;

    @Override
    public JobResult execute(String externalData) {
        //同步渠道资产银行
        contractService.syncChannelAssetBank();
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }

}
