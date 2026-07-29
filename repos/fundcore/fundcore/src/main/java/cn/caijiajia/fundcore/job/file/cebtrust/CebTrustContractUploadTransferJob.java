package cn.caijiajia.fundcore.job.file.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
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
@CebTrustJobActive
@JobInfo(jobName = "cebTrustContractUploadTransferJob")
public class CebTrustContractUploadTransferJob extends AbstractCebTrustFileTransferJob {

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
