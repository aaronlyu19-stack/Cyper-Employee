package cn.caijiajia.fundcore.job.esign.haiercfc;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2021-05-06.
 */
@JobInfo
public class HaiercashESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为HAMIBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAIERCASH.name());
        return externalData;
    }
}