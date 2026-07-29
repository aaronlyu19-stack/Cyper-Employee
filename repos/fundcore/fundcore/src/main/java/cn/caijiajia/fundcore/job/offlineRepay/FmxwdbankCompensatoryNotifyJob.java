package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.fmbank.FmbankCompensatoryNotifyService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 富民小微贷贷后数据通知job
 */
@Slf4j
@JobInfo(jobName = "fmxwdbankCompensatoryNotifyJob")
public class FmxwdbankCompensatoryNotifyJob extends FundcoreJobExecutor {

    @Autowired
    private FmbankCompensatoryNotifyService fmbankCompensatoryNotifyService;

    @Override
    protected void executeInternal(String externalData) {
        List<Date> dateList = DateUtils.covertHandleDateList(externalData);
        dateList.forEach(fmbankCompensatoryNotifyService::execute);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FMXWDBANK.name());
        return externalData;
    }
}
