package cn.caijiajia.fundcore.job.file.lanhaibank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 蓝海清算文件
 * @author liuhai
 * @Date : 2023/5/15
 */
@JobInfo(jobName = "lanHaiBankLiquidationFileTransferJob")
public class LanHaiBankLiquidationFileTransferJob extends AbstractLanHaiBankFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.LIQUIDATION;
    }

}