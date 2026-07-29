package cn.caijiajia.fundcore.job.file.bqdbank;

import cn.caijiajia.fundcore.config.job.BqdBankJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 青岛银行新系统还款文件生成&上传资方的Job
 *
 * @author wangyue
 */
@JobInfo
@BqdBankJobActive
public class BqdBankRepayFileTransferJob extends AbstractBqdBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }

}