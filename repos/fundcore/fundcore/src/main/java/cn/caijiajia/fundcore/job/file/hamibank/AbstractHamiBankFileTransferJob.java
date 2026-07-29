package cn.caijiajia.fundcore.job.file.hamibank;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * Created by huangshimin on 2020-03-04.
 */
public abstract class AbstractHamiBankFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAMIBANK.name());
        return externalData;
    }
}

