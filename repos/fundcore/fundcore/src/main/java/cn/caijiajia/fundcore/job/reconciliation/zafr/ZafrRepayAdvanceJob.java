package cn.caijiajia.fundcore.job.reconciliation.zafr;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.zafr.ZafrRepayAdvanceService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 众安分润-提前还款推送
 */
@Slf4j
@JobInfo(jobName = "zafrRepayAdvanceJob")
public class ZafrRepayAdvanceJob extends FundcoreJobExecutor {
    @Autowired
    private ZafrRepayAdvanceService zafrRepayAdvanceService;
    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
        } else {
            startDt = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        zafrRepayAdvanceService.execute(startDt);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZAFR.name());
        return externalData;
    }
}
