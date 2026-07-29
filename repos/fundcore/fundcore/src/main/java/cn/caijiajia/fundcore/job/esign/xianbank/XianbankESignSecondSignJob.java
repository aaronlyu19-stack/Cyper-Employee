package cn.caijiajia.fundcore.job.esign.xianbank;

import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * Created by huangshimin on 2020-09-04.
 */
@JobInfo
public class XianbankESignSecondSignJob extends ESignRechargeSignJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XIANBANK.name());
        return externalData;
    }
}
