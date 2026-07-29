package cn.caijiajia.fundcore.job.file.ccicbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * @Description: 大地协议推送
 * @Author: zhanghua
 * @CreateDate: 2019/12/18 10:57 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/12/18 10:57 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@JobInfo(jobName = "ccicbankContractFileTransferJob")
@Slf4j
public class CcicbankContractFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CCICBANK.name());
        return externalData;
    }

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.CONTRACTUPLOAD;
    }
}
