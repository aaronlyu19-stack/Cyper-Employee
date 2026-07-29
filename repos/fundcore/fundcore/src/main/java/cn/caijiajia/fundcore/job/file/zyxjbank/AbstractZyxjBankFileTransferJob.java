package cn.caijiajia.fundcore.job.file.zyxjbank;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

public abstract class AbstractZyxjBankFileTransferJob  extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXJBANK.name());
        return externalData;
    }
}
