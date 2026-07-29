package cn.caijiajia.fundcore.job.file.syxj;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;


/**
 * 盛银代偿文件job
 */
@Slf4j
@JobInfo(jobName = "syxjMarginFileTransferJob")
public class SyxjMarginFileTransferJob extends AbstractSyxjFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
