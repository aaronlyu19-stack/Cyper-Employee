package cn.caijiajia.fundcore.job.file.cebtrust;

import cn.caijiajia.fundcore.config.job.CebTrustJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 光大信托客户资料上传
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 09:44
 * @Version 1.0
 **/
@CebTrustJobActive
@JobInfo(jobName = "cebTrustCustInfoFileTransferJob")
public class CebTrustCustInfoFileTransferJob extends AbstractCebTrustFileTransferJob {

    /**
     * 获取业务类型
     *
     * @return
     */
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CUSTINFO;
    }

}
