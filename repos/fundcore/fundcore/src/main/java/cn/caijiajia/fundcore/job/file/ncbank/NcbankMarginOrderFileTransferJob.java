package cn.caijiajia.fundcore.job.file.ncbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.hrbank.AbstractHrBankFileTransferJob;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 代偿后还款借据变更文件
 */
@JobInfo
public class NcbankMarginOrderFileTransferJob extends AbstractNcbankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.MARGINORDERDETAIL;
    }

}