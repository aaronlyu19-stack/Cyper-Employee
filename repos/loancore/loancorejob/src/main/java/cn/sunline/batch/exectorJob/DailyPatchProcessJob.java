package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.acm.service.OperationService;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

/**
 * @program loancore
 * @description: 日切跑批补偿处理
 * @author: moruihai
 * @create: 2021/03/25 15:01
 */

@JobInfo(jobName = "dailyPatchProcessJob")
public class DailyPatchProcessJob extends JobExecutor {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private OperationService operatorService;

    @Autowired
    private RKbBatchInst rkbBatchInst;

    @Autowired
    private SystemStatusService systemStatusService;

    private static final String CLS_DAILY_INST_ID = "1";

    // externalData 在配置Trigger时或者手动触发job时传入,需在配置Trigger时这是值为我们批量的batchInstId
    @Override
    public JobResult execute(String externalData) {
        try {
            logger.info("启动批量实例id为:{}",externalData);
            KC.threadLocal.setUserId(Constants.USER_ID);
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            //判断当天正常跑批是否结束
            if(judgeDailyBatchStatus()){
                operatorService.startBatch(Arrays.asList(externalData));
            }

        } catch (Exception e) {
            logger.error("启动补偿批量异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private boolean judgeDailyBatchStatus(){
        Date bizDate = systemStatusService.getSystemStatus().getBizDate();
        KbBatchInst inst = rkbBatchInst.findById(Long.valueOf(CLS_DAILY_INST_ID))
                .orElseThrow(new ProcessException("批量实例不存在"));

        if (JobStatusDef.COMPLETED.equals(inst.getJobStatus()) &&
                KC.date.truncatedCompareTo(bizDate, inst.getCompletedTime(), Calendar.DATE) ==0) { return true;

        }
        return false;

    }
}
