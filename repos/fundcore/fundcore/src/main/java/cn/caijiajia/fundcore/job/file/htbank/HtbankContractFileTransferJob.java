package cn.caijiajia.fundcore.job.file.htbank;

import cn.caijiajia.fundcore.config.job.HtbankJobActive;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description: 华通银行协议上传
 * @Author: zhanghua
 * @CreateDate: 2019/11/15 2:46 下午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/15 2:46 下午
 * @UpdateRemark:
 * @Version: 1.0
 */
@HtbankJobActive
@JobInfo(jobName = "htbankContractFileTransferJob")
@Slf4j
public class HtbankContractFileTransferJob extends AbstractHtFileTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CONTRACTUPLOAD;
    }
}
