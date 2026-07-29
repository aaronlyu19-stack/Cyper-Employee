package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.czbank.CzBankCompensatoryNotifyService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;


/**
 * 稠州银行贷后数据通知job
 */
@Slf4j
@JobInfo(jobName = "czbankCompensatoryNotifyJob")
public class CzBankCompensatoryNotifyJob extends FundcoreJobExecutor {

    @Autowired
    private CzBankCompensatoryNotifyService czBankCompensatoryNotifyService;

    @Override
    public void executeInternal(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            czBankCompensatoryNotifyService.execute(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate());
            return;
        }

        if (externalData.contains("-")) {
            String[] splitResult = externalData.split("-");
            Date date = DateUtils.stringToDate(splitResult[0].trim(), DateStyle.YYYYMMDD);
            Date endDate = DateUtils.stringToDate(splitResult[1].trim(), DateStyle.YYYYMMDD);
            if (date != null && endDate != null && DateTimeComparator.getInstance().compare(date, endDate) <= 0) {
                DateTime begin = new DateTime(date);
                DateTime end = new DateTime(endDate);
                log.info("开始推送日期从{}到{}", date, endDate);
                while (end.isAfter(begin)) {
                    czBankCompensatoryNotifyService.execute(begin.withTimeAtStartOfDay().toDate());
                    begin = begin.plusDays(1);
                }
            }
            return;
        }

        if (externalData.contains(",")) {
            List<String> dayList = Splitter.on(",").splitToList(externalData);
            dayList.forEach(d -> {
                Date date = DateUtils.stringToDate(d, DateStyle.YYYYMMDD);
                czBankCompensatoryNotifyService.execute(new DateTime(date).withTimeAtStartOfDay().toDate());
            });
        }


    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.CZBANK.name());
        return externalData;
    }


}

