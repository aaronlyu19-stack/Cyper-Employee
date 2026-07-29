package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.syxj.SyxjRepayAdvanceService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 盛银消金-提前还款推送
 */
@Slf4j
@JobInfo(jobName = "syxjRepayAdvanceJob")
public class SyxjRepayAdvanceJob extends FundcoreJobExecutor {
    @Autowired
    private SyxjRepayAdvanceService syxjRepayAdvanceService;
    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
        } else {
            startDt = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        syxjRepayAdvanceService.execute(startDt);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SYXJ.name());
        return externalData;
    }
}
