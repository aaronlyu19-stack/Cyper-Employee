package cn.caijiajia.fundcore.job.file.syxj;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * 盛银消金 文件传输
 */
public abstract class AbstractSyxjFileTransferJob extends AbstractFileGenAndTransferJob {
    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SYXJ.name());
        return externalData;
    }
}
