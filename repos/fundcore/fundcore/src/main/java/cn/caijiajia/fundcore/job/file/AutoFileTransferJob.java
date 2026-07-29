package cn.caijiajia.fundcore.job.file;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.annotations.AutoGenerate;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * @Description: 协议上传
 * @Author: zhanghua
 * @Date: 2021/6/10
 */
@JobInfo
@AutoGenerate(autoDateSource = true)
public class AutoFileTransferJob extends AbstractFileGenAndTransferJob {


    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CONTRACTUPLOAD;
    }
}
