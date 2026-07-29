package cn.caijiajia.fundcore.job.file.zyxfbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 放款日终文件
 */
@Slf4j
@JobInfo(jobName = "zyxfBankLendFileTransferJob")
public class ZyxfBankLendFileTransferJob extends AbstractZyxfBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.LEND;
    }
}
