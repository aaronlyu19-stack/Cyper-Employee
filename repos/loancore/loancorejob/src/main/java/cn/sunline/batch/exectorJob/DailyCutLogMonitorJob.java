package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchInst;
import cn.sunline.batch.infrastructure.server.repos.RKbBatchStepExecution;
import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.batch.infrastructure.shared.model.KbBatchInst;
import cn.sunline.batch.infrastructure.shared.model.KbBatchStepExecution;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.own.batch.logmonitor.DailyCutLogMonitorService;
import cn.sunline.cls.own.batch.logmonitor.LCLogMonitorUtils;
import cn.sunline.cls.own.service.api.logmonitor.DailyCutLogInfo;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.exception.ProcessException;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Collections;

/**
 * @program loancore
 * @description: 日切相关功能log监控
 * @author: moruihai
 * @create: 2021/01/11 17:17
 */
@JobInfo(jobName = "dailyCutLogMonitorJob")
public class DailyCutLogMonitorJob extends JobExecutor {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private RKbBatchInst rkbBatchInst;
    
    @Autowired
    private RKbBatchStepExecution rKbBatchStepExecution;

    @Autowired
    private DailyCutLogMonitorService dailyCutLogMonitorService;

    @Autowired
    private LCLogMonitorUtils logMonitorUtils;
    //日切
    private static final String CUT_DAY_TRIGGER = "1";
    //跑批
    private static final String DAILY_BATCH_TRIGGER = "2";
    //逾期未结转
    private static final String UN_ARCU_TRIGGER = "3";
    //全部相关日切任务监控
    private static final String ALL_TRIGGER = "all";

    private static final String CLS_DAILY_INST_ID = "1";

    @Override
    public JobResult execute(String externalData) {
        try {
            logger.info("启动批量dailyCutLogMonitorJob实例id为:{}",externalData);
            KC.threadLocal.setUserId(Constants.USER_ID);
            KC.threadLocal.setCurrentOrg(Constants.ORG);
            dealMonitorJob(externalData);
        }catch (Exception e) {
        logger.error("启动批量异常", e);
        return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
    }
		return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
}

    public void dealMonitorJob(String parm){
        if(CUT_DAY_TRIGGER.equals(parm)){
            dailyCutLogMonitorService.cutDayLogMonitor();

        }else if(DAILY_BATCH_TRIGGER.equals(parm)){
            dailyBatchLogMonitor();

        }else if(UN_ARCU_TRIGGER.equals(parm)){
            dailyCutLogMonitorService.unArcuLogMonitor();
        } else if(ALL_TRIGGER.equals(parm)) {
            // 检查跑批任务是否完成
            this.dailyBatchAllLogMonitor();
            // 检查日切任务是否完成
            dailyCutLogMonitorService.dailyCutDayLogMonitor();
            // 检查是否有逾期未结转
            dailyCutLogMonitorService.dailyUnArcuLogMonitor();
        }
    }

    private void dailyBatchLogMonitor(){
        KbBatchInst inst = rkbBatchInst.findById(Long.valueOf(CLS_DAILY_INST_ID))
                .orElseThrow(new ProcessException("批量实例不存在"));

        if (!JobStatusDef.COMPLETED.equals(inst.getJobStatus())) {
            dailyCutLogMonitorService.calDailyBatchLogMonitor();
        }
    }

    /**
     * 监控跑批任务执行状态
     */
    private void dailyBatchAllLogMonitor() {
        KbBatchInst inst = rkbBatchInst.findById(Long.valueOf(CLS_DAILY_INST_ID))
                .orElseThrow(new ProcessException("批量实例不存在"));
        DailyCutLogInfo dailyCutLogInfo = new DailyCutLogInfo();
        dailyCutLogInfo.setJobId(inst.getJobXmlId());
        dailyCutLogInfo.setJobStatus(inst.getJobStatus().name());
        dailyCutLogInfo.setCompletedTime(DateUtils.format(inst.getCompletedTime(), DateUtils.YYYY_MM_DD_HH_MM_SS));
        dailyCutLogInfo.setBizKey(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getKey());
        dailyCutLogInfo.setDesc(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getDesc());
        logMonitorUtils.logMonitor(dailyCutLogInfo);
        ArrayList<String> stepNames = Lists.newArrayList();
        Collections.addAll(stepNames, "daily6000", "stmtProcStep", "daily3000", "daily7500", "daily9000");
        for (String stepName : stepNames) {
            KbBatchStepExecution stepExecution = rKbBatchStepExecution.findByJobExecutionIdAndStepName(inst.getJobExecutionId(), stepName);
            DailyCutLogInfo dailyCutLogInfoStep = new DailyCutLogInfo();
            dailyCutLogInfoStep.setJobId(stepExecution.getStepName());
            dailyCutLogInfoStep.setJobStatus(stepExecution.getStepStatus().name());
            dailyCutLogInfoStep.setCompletedTime(DateUtils.format(stepExecution.getEndTime(), DateUtils.YYYY_MM_DD_HH_MM_SS));
            dailyCutLogInfoStep.setBizKey(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getKey());
            dailyCutLogInfoStep.setDesc(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getDesc());
            logMonitorUtils.logMonitor(dailyCutLogInfoStep);
            logger.info("核心跑批步骤任务监控jobId:[{}],stepName:[{}],状态为[{}]",dailyCutLogInfo.getJobId(),stepName,dailyCutLogInfoStep.getJobStatus());
        }
    }
}
