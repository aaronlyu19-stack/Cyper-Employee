package cn.caijiajia.channelcoreapi.api.job.recharge;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.service.file.impl.RechargeReconTradeBatchFileService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * 账务回灌文件任务分片合并任务
 * @author shaowei.duan
 * @date 2025-06-15
 */
@JobInfo(jobName = "rechargeReconShardingMergeFileJob")
public class RechargeReconShardingMergeFileJob extends BaseRechargeReconFileJob {
    @Autowired
    private RechargeReconTradeBatchFileService rechargeReconTradeBatchFileService;
    
    @Override
    protected JobResult handle(RechargeReconFileBO reconFileBO) {
        rechargeReconTradeBatchFileService.handleTradeBatchFileShardingMerge(reconFileBO);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    protected List<TradeBatchFileType> getFileType() {
        return Arrays.asList(
                TradeBatchFileType.REPAY_PLAN_FILE,
                TradeBatchFileType.LEND_FILE,
                TradeBatchFileType.REPAY_FILE,
                //TradeBatchFileType.CREDIT_FILE,
                TradeBatchFileType.COMPENSATE_FILE,
                TradeBatchFileType.CONTRACT_FILE,
                TradeBatchFileType.CERT_FILE);
    }

    @Override
    protected Indicator isSharding() {
        return Indicator.N;
    }

    @Override
    protected TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.I;
    }

}
