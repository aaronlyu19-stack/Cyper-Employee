package cn.caijiajia.fundcore.job.file.zyxfbankv4;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.zyxfbank.AbstractZyxfBankFileTransferJob;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@JobInfo(jobName = "zyxfBankV4RepayFileTransferJob")
public class ZyxfBankV4RepayFileTransferJob extends AbstractZyxfBankV4FileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
