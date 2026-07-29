package cn.caijiajia.channelcoreapi.api.job.recon;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * <pre>
 * 协议对账文件推送（借款）
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/27
 */
@JobInfo
public class ContractReconFileJob extends BaseReconFileJob {

    @Override
    protected TradeBatchFileType getFileType() {
        return TradeBatchFileType.CONTRACT_FILE;
    }
}
