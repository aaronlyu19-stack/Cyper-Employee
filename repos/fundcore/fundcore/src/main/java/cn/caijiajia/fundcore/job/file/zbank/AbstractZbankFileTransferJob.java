package cn.caijiajia.fundcore.job.file.zbank;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * 光大动态数据源获取
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 10:25
 * @Version 1.0
 **/
public abstract class AbstractZbankFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZBANK.name());
        return externalData;
    }
}
