package cn.caijiajia.fundcore.job.withhold.dyxwdbank;


import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.standard.AbstractFundStandardFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

import static cn.caijiajia.fundcore.enums.FileGenTypeEnum.WITHHOLDFILE;

/**
 * description 东营银行代扣指令文件上传job
 */
@JobInfo(jobName = "dyxwdbankWithHoldJob")
public class DyxwdbankWithHoldJob extends AbstractFundStandardFileGenAndTransferJob {
    @Override
    protected FileGenTypeEnum getGenType() {
        return WITHHOLDFILE;
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DYXWDBANK.name());
        return externalData;
    }
}
