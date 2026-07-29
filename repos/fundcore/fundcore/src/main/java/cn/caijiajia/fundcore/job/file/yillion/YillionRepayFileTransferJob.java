package cn.caijiajia.fundcore.job.file.yillion;

import cn.caijiajia.fundcore.config.job.YillionJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;


/**
 * 亿联银行还款文件生成
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 11:31 上午
 * @Version 1.0
 **/
@JobInfo
@YillionJobActive
public class YillionRepayFileTransferJob extends AbstractYillionFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAY;
    }
}