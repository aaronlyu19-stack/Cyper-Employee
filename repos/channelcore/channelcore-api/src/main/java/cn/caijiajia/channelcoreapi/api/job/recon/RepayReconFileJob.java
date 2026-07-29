package cn.caijiajia.channelcoreapi.api.job.recon;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * <pre>
 * 还款对账文件推送
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/27
 */
@JobInfo
public class RepayReconFileJob extends BaseReconFileJob {

    @Override
    protected TradeBatchFileType getFileType() {
        return TradeBatchFileType.REPAY_FILE;
    }
}
