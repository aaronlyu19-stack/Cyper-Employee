package cn.caijiajia.fundcore.job.file.zyxjbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JobInfo(jobName = "zyxjBankRepayFileTransferJob")
public class ZyxjBankRepayFileTransferJob extends AbstractZyxjBankFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
