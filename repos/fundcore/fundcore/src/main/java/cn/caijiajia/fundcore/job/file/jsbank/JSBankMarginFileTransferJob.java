package cn.caijiajia.fundcore.job.file.jsbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.standard.AbstractFundStandardFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 江苏银行追偿文件
 */
@JobInfo(jobName = "jsBankMarginFileTransferJob")
public class JSBankMarginFileTransferJob extends AbstractFundStandardFileGenAndTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.MARGINFILE;
    }


    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.JSBANK.name());
        return externalData;
    }

}
