package cn.caijiajia.channelcoreapi.api.job.recon;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * <pre>
 * 还款计划对账文件推送
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/27
 */
@JobInfo
public class RepayPlanReconFileJob extends BaseReconFileJob {

    @Override
    protected TradeBatchFileType getFileType() {
        return TradeBatchFileType.REPAY_PLAN_FILE;
    }
}
