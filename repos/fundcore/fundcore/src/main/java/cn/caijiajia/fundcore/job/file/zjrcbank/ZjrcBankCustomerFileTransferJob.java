package cn.caijiajia.fundcore.job.file.zjrcbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2019-11-07.
 */
@JobInfo(jobName = "zjrcBankCustomerFileTransferJob")
public class ZjrcBankCustomerFileTransferJob extends AbstractZjrcBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CUSTINFO;
    }
}
