package cn.caijiajia.fundcore.job.lpr.zyxjbank;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.lpr.QueryLPRInfoJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.BatchJobSynService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 中原查询LPR信息
 *
 * @author GengZhuozhuo
 * @date 2022-02-23
 */
@JobInfo(jobName = "zyxjBankQueryLPRInfoJob")
public class ZyxjBankQueryLPRInfoJob extends FundcoreJobExecutor {

    @Autowired
    private ZyxjBankLPRInfoService zyxjBankLPRInfoService;


    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        zyxjBankLPRInfoService.executeJob(ReconciliationConstant.TYPE_LPR, date);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXJBANK.name());
        return externalData;
    }
}
