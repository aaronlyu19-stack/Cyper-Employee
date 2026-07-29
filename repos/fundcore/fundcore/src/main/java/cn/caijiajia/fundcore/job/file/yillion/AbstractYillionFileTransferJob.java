package cn.caijiajia.fundcore.job.file.yillion;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**
 * 亿联文件传输
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 11:22 上午
 * @Version 1.0
 **/
public abstract class AbstractYillionFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        return externalData;
    }
}
