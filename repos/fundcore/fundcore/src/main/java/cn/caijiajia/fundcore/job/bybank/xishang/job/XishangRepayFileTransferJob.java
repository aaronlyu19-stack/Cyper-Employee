package cn.caijiajia.fundcore.job.bybank.xishang.job;

import cn.caijiajia.fundcore.config.job.XishangJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;


/**
 * 锡商将代偿后的用户还款数据以文件形式推送资方
 */
@JobInfo
@XishangJobActive
public class XishangRepayFileTransferJob extends AbstractXishangFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }

}