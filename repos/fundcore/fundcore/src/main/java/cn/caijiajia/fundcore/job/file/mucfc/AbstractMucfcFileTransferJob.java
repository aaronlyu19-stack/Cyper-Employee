package cn.caijiajia.fundcore.job.file.mucfc;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * Created by huangshimin on 2019-08-29.
 */
public abstract class AbstractMucfcFileTransferJob extends AbstractFileGenAndTransferJob {
    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MUCFC.name());
        return externalData;
    }
}
