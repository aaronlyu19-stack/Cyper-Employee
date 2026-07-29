package cn.caijiajia.fundcore.job.repay.bank.hycfc;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.HycfcVoucherFileService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * @author liuhai
 * @Date : 2023/8/7
 */
@Slf4j
@JobInfo(jobName = "hycfcRecoveryInfoJob")
public class HycfcRecoveryInfoJob extends JobExecutor {
    @Autowired
    private HycfcVoucherFileService hycfcVoucherFileService;
    @Override
    public JobResult execute(String externalData) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HYCFC.name());
            Date generateDate = DateTime.now().minusDays(1).withTimeAtStartOfDay().toDate();
            if (StringUtils.isNotBlank(externalData)) {
                generateDate = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
            }
            hycfcVoucherFileService.createRecoveryFileToBank(generateDate);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }



}