package cn.caijiajia.fundcore.job.image;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * @Description: 影像资料
 * @Author: zhanghua
 * @Date: 2021/6/10
 */
@JobInfo
@AutoGenerate(autoDateSource = true)
public class AutoImageTransferJob extends AbstractFileGenAndTransferJob {


    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.IMAGEFILE;
    }
}
