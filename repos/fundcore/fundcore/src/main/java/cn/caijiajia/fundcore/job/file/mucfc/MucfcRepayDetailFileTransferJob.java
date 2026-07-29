package cn.caijiajia.fundcore.job.file.mucfc;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2019-08-29.
 */
@JobInfo(jobName = "mucfcRepayDetailFileTransferJob")
public class MucfcRepayDetailFileTransferJob extends AbstractMucfcFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
