package cn.caijiajia.fundcore.job.repay.bank;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.repay.spdbank.SpdBankFinancialCompensatoryAfterService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * @author : majunchi 
 * create at:  2022/11/14  18:06
 * @description: 浦发还款通知
 * */
@Slf4j
@JobInfo(jobName = "spdBankRepayNotifyJob")
public class SpdBankRepayNotifyJob extends JobExecutor {

    @Autowired
    private SpdBankFinancialCompensatoryAfterService spdBankFinancialCompensatoryAfterService;

    @Override
    public JobResult execute(String externalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SPDBANK.name());
            Date execDate = DateUtils.addDay(new Date(), -1);
            if (StringUtils.isNotBlank(externalData)) {
                execDate = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            }
            spdBankFinancialCompensatoryAfterService.loanAfter(execDate);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
