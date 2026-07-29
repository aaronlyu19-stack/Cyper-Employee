package cn.caijiajia.fundcore.job.file.bobank;

import cn.caijiajia.fundcore.config.job.MucfcJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.mucfc.AbstractMucfcFileTransferJob;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 蓝海正常还款，逾期分期
 *
 * @Author huxueqiang
 * @Date 2019-08-20 10:29
 * @Version 1.0
 **/
@MucfcJobActive
@JobInfo(jobName = "bobankRepayFileTransferJob")
public class BobankRepayFileTransferJob extends AbstractBobankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }

}
