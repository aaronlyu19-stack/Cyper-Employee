package cn.caijiajia.fundcore.job.reconciliation.zbank;

import cn.caijiajia.fundcore.config.job.ZbankJobActive;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.job.reconciliation.LendReconJob;
import cn.caijiajia.fundcore.job.reconciliation.RepayReconJob;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank.ZbankRepayReconService;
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
 * 众邦放款对账
 *
 * @Author wangjingyuan
 * @Date 2019-07-30 14:05
 * @Version 1.0
 **/
@Slf4j
@ZbankJobActive
@JobInfo(jobName = "zbankRepayReconJob")
public class ZbankRepayReconJob extends FundcoreJobExecutor {

    @Autowired
    private ZbankRepayReconService zbankRepayReconService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate();
        }

        zbankRepayReconService.begin(date, ReconciliationConstant.TYPE_REPAY);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.ZBANK.name());
        return externalData;
    }

}
