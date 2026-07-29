package cn.caijiajia.fundcore.job.file.zyxfbankv4;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.zyxfbank.AbstractZyxfBankFileTransferJob;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 放款日终文件
 */
@Slf4j
@JobInfo(jobName = "zyxfBankV4LendFileTransferJob")
public class ZyxfBankV4LendFileTransferJob extends AbstractZyxfBankV4FileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.LEND;
    }
}
