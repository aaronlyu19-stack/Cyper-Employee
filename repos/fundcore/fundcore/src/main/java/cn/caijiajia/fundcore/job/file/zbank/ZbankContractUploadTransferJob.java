package cn.caijiajia.fundcore.job.file.zbank;

import cn.caijiajia.fundcore.config.job.ZbankJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 光大信托合同上传
 *
 * @Author wangjingyuan
 * @Date 2019-07-12 13:53
 * @Version 1.0
 **/
@Slf4j
@ZbankJobActive
@JobInfo(jobName = "zbankContractUploadTransferJob")
public class ZbankContractUploadTransferJob extends AbstractZbankFileTransferJob {

    /**
     * 获取业务类型
     *
     * @return
     */
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CONTRACTUPLOAD;
    }

}
