package cn.caijiajia.channelcoreapi.api.job.recon;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 账户对账文件处理任务
 *
 * @author liuchenglong
 * @date 2025-06-04 22:09
 */
@JobInfo
public class AccountReconFileJob extends BaseReconFileJob {
    @Override
    protected TradeBatchFileType getFileType() {
        return TradeBatchFileType.ACCOUNT_FILE;
    }
}
