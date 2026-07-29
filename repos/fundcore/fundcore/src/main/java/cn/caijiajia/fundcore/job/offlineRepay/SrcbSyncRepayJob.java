package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.srcb.SrcbSysRepayService;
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
 * 因当期提前还款，没有同步给资方的分期，配置了该job以后，会在还款日当天将未同步的分期同步给资方
 */
@Slf4j
@JobInfo(jobName = "srcbSyncRepayJob")
public class SrcbSyncRepayJob extends FundcoreJobExecutor {
    @Autowired
    public SrcbSysRepayService srcbSysRepayService;
    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }
        srcbSysRepayService.execute(date);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SRCBANK.toString());
        return externalData;
    }
}
