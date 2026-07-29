package cn.caijiajia.fundcore.job.bybank.xishang.job;

import cn.caijiajia.fundcore.config.job.XishangJobActive;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.xishang.XishangOfflineRepayToCompService;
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
 * 提前还款，因节假日hold导致还款信息未及时推送资方，还款日D+3将应分润数据更新为应代偿
 *
 * @author machi
 */

@Slf4j
@XishangJobActive
@JobInfo(jobName = "xishangOfflineRepayToCompJob")
public class XishangOfflineRepayToCompJob extends FundcoreJobExecutor {

    @Autowired
    private XishangOfflineRepayToCompService service;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().withTimeAtStartOfDay().toDate();
        }
        service.execute(date);
    }

    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XISHANG.toString());
        return externalData;
    }
}
