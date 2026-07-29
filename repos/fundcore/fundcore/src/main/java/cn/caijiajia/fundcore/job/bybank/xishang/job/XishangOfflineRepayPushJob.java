package cn.caijiajia.fundcore.job.bybank.xishang.job;

import cn.caijiajia.fundcore.config.job.XishangJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xishang.XishangOfflineRepayPushService;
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
 * 提前还款，定时取应分润数据，推送资方还款信息流入账，需要依赖核心
 *
 * @author machi
 */

@Slf4j
@XishangJobActive
@JobInfo(jobName = "xishangOfflineRepayPushJob")
public class XishangOfflineRepayPushJob extends FundcoreJobExecutor {

    @Autowired
    private XishangOfflineRepayPushService service;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().withTimeAtStartOfDay().toDate();
        }

        //分润数据推送资方
        service.begin(date, ReconciliationConstant.TYPE_REBATE);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHANG.toString());
        return externalData;
    }
}
