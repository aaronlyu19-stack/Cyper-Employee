package cn.caijiajia.fundcore.job.file.zbbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 众邦银行代偿还款文件生成&上传资方的Job
 *
 */
@JobInfo
public class ZbBankRepayDetailFileTransferJob extends AbstractZbBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }

}