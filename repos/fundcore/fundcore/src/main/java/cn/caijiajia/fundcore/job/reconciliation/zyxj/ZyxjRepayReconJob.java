package cn.caijiajia.fundcore.job.reconciliation.zyxj;

import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zyxj.ZyxjRepayReconService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.Week;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@JobInfo(jobName = "zyxjRepayReconJob")
public class ZyxjRepayReconJob extends FundcoreJobExecutor {

    @Autowired
    private ZyxjRepayReconService zyxjRepayReconService;

    @Override
    protected void executeInternal(String externalData) {
        List<Date> dateList = new ArrayList<>();
        if (StringUtils.isNotBlank(externalData)) {
            dateList.add(DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD));
        } else {
            //修改：当时间为周一，执行礼拜的还款对账
            Week week = DateUtils.getWeek(DateTime.now().toDate());
            if (week.getName_en().equals(Week.MONDAY.getName_en())) {
                dateList.add(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate());
                dateList.add(DateTime.now().plusDays(-2).withTimeAtStartOfDay().toDate());
                dateList.add(DateTime.now().plusDays(-3).withTimeAtStartOfDay().toDate());
            } else {
                dateList.add(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate());
            }
        }

        for (Date date : dateList) {
            zyxjRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
        }
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZYXJ.name());
        return externalData;
    }
}
