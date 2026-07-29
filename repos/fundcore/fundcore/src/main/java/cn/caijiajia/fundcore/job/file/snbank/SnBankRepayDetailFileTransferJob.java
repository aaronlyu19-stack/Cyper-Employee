package cn.caijiajia.fundcore.job.file.snbank;

import cn.caijiajia.fundcore.config.job.BqdBankJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 苏宁银行还款文件生成&上传资方的Job
 *
 */
@JobInfo
public class SnBankRepayDetailFileTransferJob extends AbstractSnBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }

}