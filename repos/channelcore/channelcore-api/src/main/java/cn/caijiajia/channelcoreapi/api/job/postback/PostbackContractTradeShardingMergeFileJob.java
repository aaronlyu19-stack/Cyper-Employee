package cn.caijiajia.channelcoreapi.api.job.postback;

import java.util.Arrays;
import java.util.List;

import cn.caijiajia.channelcoreapi.api.job.recharge.BaseRechargeReconFileJob;
import org.springframework.beans.factory.annotation.Autowired;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.service.file.impl.RechargeReconTradeBatchFileService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.util.StrUtil;

/**
 * 协议回传分片合并任务
 * @author shaowei.duan
 * @date 2025-06-15
 */
@JobInfo(jobName = "postbackContractTradeShardingMergeFileJob")
public class PostbackContractTradeShardingMergeFileJob extends BaseRechargeReconFileJob {
    @Autowired
    private RechargeReconTradeBatchFileService rechargeReconTradeBatchFileService;
    
    @Override
    protected JobResult handle(RechargeReconFileBO reconFileBO) {
        rechargeReconTradeBatchFileService.handleTradeBatchFileShardingMerge(reconFileBO);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    protected List<TradeBatchFileType> getFileType() {
        return Arrays.asList(TradeBatchFileType.CONTRACT_FILE,TradeBatchFileType.CREDIT_CONTRACT_FILE);
    }

    @Override
    protected String getBatchNo(RechargeReconFileBO reconFileBO) {
        return StrUtil.format("{}-{}-{}", reconFileBO.getChannel(),
                TradeBatchFileTransfer.O.name(),
                DateUtil.format(DateUtil.yesterday(), "yyyyMMdd"));
    }
    
    @Override
    protected Indicator isSharding() {
        return Indicator.N;
    }

    @Override
    protected TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.O;
    }

}
