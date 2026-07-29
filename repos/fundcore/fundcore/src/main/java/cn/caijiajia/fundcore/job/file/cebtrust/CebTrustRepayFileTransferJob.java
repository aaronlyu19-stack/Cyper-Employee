package cn.caijiajia.fundcore.job.file.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 光大信托还款文件Job
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 10:30
 * @Version 1.0
 **/
@CebTrustJobActive
@JobInfo(jobName = "cebTrustRepayFileTransferJob")
public class CebTrustRepayFileTransferJob extends AbstractCebTrustFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }
}
