package cn.caijiajia.fundcore.job.reconciliation.qinnobank;

import cn.caijiajia.fundcore.config.job.QinnobankJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.qinnobank.QinnobankCompensatoryReconService;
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
 * 锡商代偿对账
 **/
@Slf4j
@QinnobankJobActive
@JobInfo(jobName = "qinnobankCompensatoryReconJob")
public class QinnobankCompensatoryReconJob extends FundcoreJobExecutor {

    @Autowired
    private QinnobankCompensatoryReconService qinnobankCompensatoryReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        qinnobankCompensatoryReconService.begin(date, ReconciliationConstant.TYPE_COMPENSATORY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.QINNOBANK.name());
        return externalData;
    }

}
