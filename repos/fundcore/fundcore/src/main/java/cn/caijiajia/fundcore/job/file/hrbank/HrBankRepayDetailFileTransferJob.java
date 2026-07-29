package cn.caijiajia.fundcore.job.file.hrbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 众邦银行代偿还款文件生成&上传资方的Job
 *
 */
@JobInfo
public class HrBankRepayDetailFileTransferJob extends AbstractHrBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }

}