package cn.caijiajia.fundcore.job.file.yillion;

import cn.caijiajia.fundcore.config.job.YillionJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 亿联银行还款明细文件
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 3:38 下午
 * @Version 1.0
 **/
@JobInfo
@YillionJobActive
public class YillionRepayDetailFileTransferJob extends AbstractYillionFileTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }
}
