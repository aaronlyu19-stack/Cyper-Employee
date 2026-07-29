package cn.caijiajia.fundcore.job.esign.pacfc;

import cn.caijiajia.fundcore.job.esign.CommonESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * @author liuhai
 * @Date : 2022/11/19
 */
@JobInfo(jobName = "pacfcCommonESignRechargeSignJob")
public class PacfcCommonESignRechargeSignJob extends CommonESignRechargeSignJob {
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.PACFC.name());
        return externalData;
    }
}
