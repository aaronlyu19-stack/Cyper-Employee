package cn.caijiajia.fundcore.job.file.ncbank;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * 宁波通商银行新系统文件传输抽象类
 */
public abstract class AbstractNcbankFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData 外部参数
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.NCBANK.name());
        return externalData;
    }
}
