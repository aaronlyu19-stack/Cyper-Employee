package cn.caijiajia.fundcore.job.file.zyxjbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 放款日终文件
 */
@Slf4j
@JobInfo(jobName = "zyxjBankLendFileTransferJob")
public class ZyxjBankLendFileTransferJob extends AbstractZyxjBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.LEND;
    }
}
