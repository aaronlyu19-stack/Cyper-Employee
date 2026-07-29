package cn.caijiajia.fundcore.job.file.zybank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JobInfo(jobName = "zybankRepayFileTransferJob")
public class ZybankRepayFileTransferJob extends AbstractZyBankTrustFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }
}
