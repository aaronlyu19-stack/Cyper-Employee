package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.standard.esign.PsbcxjCreditEsignFixService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;

/**
 * @author yuboyang
 */

@Slf4j
@Service
@JobInfo(jobName = "psbcxjCreditEsignFixJob")
public class PsbcxjCreditEsignFixJob extends JobExecutor {
    @Autowired
    private PsbcxjCreditEsignFixService psbcxjCreditEsignFixService;

    @Override
    public JobResult execute(String externalData) {
        try {
            if (StringUtils.isNotEmpty(externalData)) {
                ArrayList<String> strings = Lists.newArrayList(Splitter.on(",").splitToList(externalData));
                Date beginDt = DateUtils.stringToDate(strings.get(0), "yyyyMMdd");
                Date endDt = DateUtils.stringToDate(strings.get(1), "yyyyMMdd");
                DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.PSBCXJ.name());
                psbcxjCreditEsignFixService.recharge(beginDt, endDt);
            }

        } catch (Exception e) {
            log.warn("中邮修复协议补传异常", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
