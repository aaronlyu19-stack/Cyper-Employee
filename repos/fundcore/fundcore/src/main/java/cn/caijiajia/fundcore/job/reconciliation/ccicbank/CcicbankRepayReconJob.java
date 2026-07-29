package cn.caijiajia.fundcore.job.reconciliation.ccicbank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.reconciliation.RepayReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.ccicbank.CcicbankRepayReconService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.htbank.HtbankRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 大地保险放款对账
 **/
@JobInfo(jobName = "ccicbankRepayReconJob")
public class CcicbankRepayReconJob extends RepayReconJob {

    @Autowired
    public CcicbankRepayReconService ccicbankRepayReconService;
    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CCICBANK.name());
        return externalData;
    }
    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        ccicbankRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }


}
