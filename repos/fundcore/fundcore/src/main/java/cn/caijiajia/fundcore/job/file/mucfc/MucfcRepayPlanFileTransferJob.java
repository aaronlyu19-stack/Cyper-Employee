package cn.caijiajia.fundcore.job.file.mucfc;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.config.job.MucfcJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 招联还款计划
 *
 * @Author huxueqiang
 * @Date 2019-08-20 10:29
 * @Version 1.0
 **/
@MucfcJobActive
@JobInfo(jobName = "mucfcRepayPlanFileTransferJob")
public class MucfcRepayPlanFileTransferJob extends AbstractMucfcFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYPLAN;
    }
}
