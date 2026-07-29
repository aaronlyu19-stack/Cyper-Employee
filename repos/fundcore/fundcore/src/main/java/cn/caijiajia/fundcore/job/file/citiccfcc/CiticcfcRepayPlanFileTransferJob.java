package cn.caijiajia.fundcore.job.file.citiccfcc;

import cn.caijiajia.fundcore.config.job.CiticcfcJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2019-07-05.
 */
@CiticcfcJobActive
@JobInfo(jobName = "citiccfcRepayPlanFileTransferJob")
public class CiticcfcRepayPlanFileTransferJob extends AbstractCiticcfcFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYPLAN;
    }
}
