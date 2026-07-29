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
public class GenerateReconciliationRecordsJob extends JobExecutor {

    @Autowired
    private ReconciliationService reconciliationService;

    @Override
    public JobResult execute(String externalData) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern(DateUtil.DATE_FORMAT_WITH_HYPHEN));
        log.info("-------------生成对公对账记录开始执行{}-------------", date);
        long startTime = System.currentTimeMillis();
        //生成对公对账记录
        reconciliationService.generateReconciliationRecords();
        long endTime = System.currentTimeMillis();
        log.info("-------------生成对公对账记录执行结束{}----总耗时{}--------", date,endTime-startTime);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}