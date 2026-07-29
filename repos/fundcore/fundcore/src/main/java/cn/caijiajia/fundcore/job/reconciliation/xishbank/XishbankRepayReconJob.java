package cn.caijiajia.fundcore.job.reconciliation.xishbank;

import cn.caijiajia.fundcore.config.job.XishbankJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.xishbank.XishbankRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 锡商还款对账
 **/
@Slf4j
@XishbankJobActive
@JobInfo(jobName = "xishbankRepayReconJob")
public class XishbankRepayReconJob extends FundcoreJobExecutor {

    @Autowired
    private XishbankRepayReconService xishbankRepayReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        xishbankRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHBANK.name());
        return externalData;
    }

}
