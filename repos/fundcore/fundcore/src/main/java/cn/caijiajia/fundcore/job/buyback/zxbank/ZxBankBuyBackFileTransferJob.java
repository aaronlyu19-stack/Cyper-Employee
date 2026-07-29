package cn.caijiajia.fundcore.job.buyback.zxbank;

import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.job.file.lanhaibank.AbstractLanHaiBankFileTransferJob;
import cn.caijiajia.fundcore.job.file.standard.AbstractFundStandardFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 振兴回购还款
 *
 * @Author huxueqiang
 * @Date 2019-08-20 10:29
 * @Version 1.0
 **/
@JobInfo(jobName = "zxBankBuyBackFileTransferJob")
public class ZxBankBuyBackFileTransferJob extends AbstractFundStandardFileGenAndTransferJob {

    @Override
    protected FileGenTypeEnum getGenType() {
        return FileGenTypeEnum.BUYBACKFILE;
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZXBANK.name());
        return externalData;
    }

}
