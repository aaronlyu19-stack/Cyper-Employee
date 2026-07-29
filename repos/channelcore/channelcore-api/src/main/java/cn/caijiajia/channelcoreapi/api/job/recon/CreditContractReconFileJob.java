package cn.caijiajia.channelcoreapi.api.job.recon;


import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 授信协议对账文件推送
 *
 * @author liuchenglong
 * @date 2025-09-17 18:36
 */
@JobInfo
public class CreditContractReconFileJob extends BaseReconFileJob {
    @Override
    protected TradeBatchFileType getFileType() {
        return TradeBatchFileType.CREDIT_CONTRACT_FILE;
    }
}

