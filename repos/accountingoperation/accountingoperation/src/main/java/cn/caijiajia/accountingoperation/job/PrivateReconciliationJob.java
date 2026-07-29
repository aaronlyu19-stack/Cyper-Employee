package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.service.ReconciliationService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@JobInfo
public class PrivateReconciliationJob extends JobExecutor {

    @Autowired
    private ReconciliationService reconciliationService;

    @Override
    public JobResult execute(String externalData) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT_WITH_HYPHEN));
        log.info("-------------非公对账开始执行{}-------------", date);
        long startTime = System.currentTimeMillis();
        //执行非对公对账
        reconciliationService.privateReconciliation();
        long endTime = System.currentTimeMillis();
        log.info("-------------非公对账执行结束{}----总耗时{}--------", date,endTime-startTime);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}