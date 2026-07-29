package cn.caijiajia.fundcore.job.file.jmx;

import cn.caijiajia.fundcore.config.job.JmxJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * 金美信信托合同上传
 **/
@Slf4j
@JmxJobActive
@JobInfo(jobName = "jmxContractUploadTransferJob")
public class JmxContractUploadTransferJob extends AbstractJmxFileTransferJob {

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
