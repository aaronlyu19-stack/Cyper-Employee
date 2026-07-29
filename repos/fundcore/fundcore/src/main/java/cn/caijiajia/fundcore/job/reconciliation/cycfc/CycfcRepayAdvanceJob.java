package cn.caijiajia.fundcore.job.reconciliation.cycfc;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.cycfc.CycfcRepayAdvanceService;
import cn.caijiajia.fundcore.service.fundcore.batch.fmbank.FmbankRepayAdvanceService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo(jobName = "cycfcRepayAdvanceJob")
public class CycfcRepayAdvanceJob extends FundcoreJobExecutor {
    @Autowired
    private CycfcRepayAdvanceService cycfcRepayAdvanceService;
    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            startDt = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            startDt = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        cycfcRepayAdvanceService.execute(startDt);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CYCFC.name());
        return externalData;
    }
}
