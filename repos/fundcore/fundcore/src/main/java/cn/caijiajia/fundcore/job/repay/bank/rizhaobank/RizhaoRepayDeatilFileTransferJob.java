package cn.caijiajia.fundcore.job.repay.bank.rizhaobank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.standard.AbstractFundStandardFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

@JobInfo(jobName = "rizhaoRepayDeatilFileTransferJob")
public class RizhaoRepayDeatilFileTransferJob extends AbstractFundStandardFileGenAndTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.REPAYDETAIL;
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.RIZHAOBANK.name());
        return externalData;
    }

}
