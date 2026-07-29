package cn.caijiajia.fundcore.job.file.byxj;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 北银消金代偿还款文件生成&上传资方的Job
 *
 */
@JobInfo(jobName = "byxjRepayDetailFileTransferJob")
public class ByxjRepayDetailFileTransferJob extends AbstractByxjFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
