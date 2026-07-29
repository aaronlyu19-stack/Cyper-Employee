package cn.caijiajia.fundcore.job.file.zyxfbank;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * 中原分润 文件传输
 */
public abstract class AbstractZyxfBankFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXFBANK.name());
        return externalData;
    }
}

