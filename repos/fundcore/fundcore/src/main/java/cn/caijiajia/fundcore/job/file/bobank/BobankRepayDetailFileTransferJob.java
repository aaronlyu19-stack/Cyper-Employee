package cn.caijiajia.fundcore.job.file.bobank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 代偿分期
 */
@JobInfo(jobName = "bobankRepayDetailFileTransferJob")
public class BobankRepayDetailFileTransferJob extends AbstractBobankFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
