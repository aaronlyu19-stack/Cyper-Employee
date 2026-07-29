package cn.caijiajia.fundcore.job.esign.yillion;

import cn.caijiajia.fundcore.job.esign.EsignRechargeSignNewJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**
 * 亿联合同回灌job
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 3:16 下午
 * @Version 1.0
 **/
@JobInfo(jobName = "yillionEsignRechargeSignNewJob")
public class YillionEsignRechargeSignNewJob extends EsignRechargeSignNewJob {

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        return externalData;
    }
}
