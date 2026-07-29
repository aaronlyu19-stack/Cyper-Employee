package cn.caijiajia.fundcore.job.file.hrbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 代偿后还款借据变更文件
 */
@JobInfo
public class HrBankMarginOrderFileTransferJob extends AbstractHrBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.MARGINORDERDETAIL;
    }

}