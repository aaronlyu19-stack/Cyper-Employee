package cn.caijiajia.fundcore.job.esign.htbank;

import cn.caijiajia.fundcore.config.job.HtbankJobActive;
import cn.caijiajia.fundcore.job.esign.ESignRechargeSignJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;

/**

* @Description:    华通银行协议回灌

* @Author:         zhanghua

* @CreateDate:     2019/11/7 6:26 下午

* @UpdateUser:     zhanghua

* @UpdateDate:     2019/11/7 6:26 下午

* @UpdateRemark:

* @Version:        1.0

*/
@HtbankJobActive
@JobInfo(jobName = "htbankESignSecondSignJob")
public class HtbankESignSecondSignJob extends ESignRechargeSignJob {

    /**
     * 设置动态数据源路由Key为HTBANK
     *
     * @param externalData
     * @return
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HTBANK.name());
        return externalData;
    }
}
