package cn.caijiajia.fundcore.job.file.lanhaibank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 蓝海代偿
 *
 * @Author huxueqiang
 * @Date 2019-08-20 10:29
 * @Version 1.0
 **/
@JobInfo(jobName = "lanhaibankMarginFileTransferJob")
public class LanHaiBankMarginFileTransferJob extends AbstractLanHaiBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.MARGINFILE;
    }

}
