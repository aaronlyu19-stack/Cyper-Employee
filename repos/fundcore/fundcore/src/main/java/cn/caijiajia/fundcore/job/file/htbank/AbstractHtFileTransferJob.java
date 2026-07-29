package cn.caijiajia.fundcore.job.file.htbank;

import cn.caijiajia.fundcore.job.file.AbstractFileGenAndTransferJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;

/**

* @Description:    华通银行数据源

* @Author:         zhanghua

* @CreateDate:     2019/12/18 10:57 上午

* @UpdateUser:     zhanghua

* @UpdateDate:     2019/12/18 10:57 上午

* @UpdateRemark:

* @Version:        1.0

*/
public abstract class AbstractHtFileTransferJob extends AbstractFileGenAndTransferJob {

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
