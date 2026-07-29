package cn.caijiajia.fundcore.job.bybank.xishang.job;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

public abstract class AbstractXishangFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData 外部参数
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHANG.name());
        return externalData;
    }

}
