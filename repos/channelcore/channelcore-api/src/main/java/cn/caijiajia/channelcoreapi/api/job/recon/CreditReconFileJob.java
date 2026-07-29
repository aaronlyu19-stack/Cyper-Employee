package cn.caijiajia.channelcoreapi.api.job.recon;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * <pre>
 * 授信对账文件推送
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/27
 */
@JobInfo
public class CreditReconFileJob extends BaseReconFileJob {

    @Override
    protected TradeBatchFileType getFileType() {
        return TradeBatchFileType.CREDIT_FILE;
    }

}
