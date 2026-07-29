package cn.caijiajia.fundcore.job.repay.bank;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.repay.plan.SpdBankFinancialRepayPlanNotifyService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author : majunchi 
 * create at:  2022/11/14  18:06
 * @description: 浦发扣款流水文件
 * */
@Slf4j
@JobInfo(jobName = "spdBankRepayPlanNotifyJob")
public class SpdBankRepayPlanNotifyJob extends JobExecutor {

    @Autowired
    private SpdBankFinancialRepayPlanNotifyService spdBankFinancialRepayPlanNotifyService;

    @Override
    public JobResult execute(String externalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.SPDBANK.name());
            spdBankFinancialRepayPlanNotifyService.readAndSend(externalData);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
