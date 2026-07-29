package cn.caijiajia.fundcore.job.margin;

import cn.caijiajia.fundcore.config.job.QinnobankJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.qinno.QinnoBankPushCompService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@QinnobankJobActive
@JobInfo(jobName = "qinnobankPushCompensatoryJob")
public class QinnobankPushCompensatoryJob extends FundcoreJobExecutor {
    @Autowired
    private QinnoBankPushCompService qinnoBankPushCompService;
    @Override
    protected void executeInternal(String externalData) {
        Date startDt;
        if (Strings.isNotEmpty(externalData)) {
            startDt = DateUtils.stringToDate(externalData, "yyyyMMdd");
        } else {
            startDt = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        qinnoBankPushCompService.execute(startDt);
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
