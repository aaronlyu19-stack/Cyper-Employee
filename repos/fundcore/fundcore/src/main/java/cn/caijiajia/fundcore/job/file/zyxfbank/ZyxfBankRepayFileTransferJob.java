package cn.caijiajia.fundcore.job.file.zyxfbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JobInfo(jobName = "zyxfBankRepayFileTransferJob")
public class ZyxfBankRepayFileTransferJob extends AbstractZyxfBankFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
