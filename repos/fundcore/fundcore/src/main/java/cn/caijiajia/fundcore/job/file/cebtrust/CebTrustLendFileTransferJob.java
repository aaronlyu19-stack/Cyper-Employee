package cn.caijiajia.fundcore.job.file.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 光大信托放款文件上传Job
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 10:29
 * @Version 1.0
 **/
@CebTrustJobActive
@JobInfo(jobName = "cebTrustLendFileTransferJob")
public class CebTrustLendFileTransferJob extends AbstractCebTrustFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.LEND;
    }
}
