package cn.caijiajia.loancore.loancorebatch;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import cn.caijiajia.loancore.springbatch.ext.SpringBatchContext;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

/**
 * @author zfl
 * @date 2024/10/28 15:00
 */
@Slf4j
@Service
public class CutDayService {

    @Autowired
    private JobExecutionService jobExecutionService;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Value("${graceSeconds:300}")
    private String graceSeconds;
    @Value("${dailyWaitTime:1000}")
    private String dailyWaitTime;
    private static final String PROCESS_DATE = "processDate";

    private static final Integer MATER_POD_INX = 0;

    public void cutDay() {
        SystemStatusDO systemStatus = dailyRepositoryProxy.querySystemStatus();
        ExceptionUtils.checkNotNull(systemStatus, "cutDay systemStatus error.");
        systemStatus.cutDay(Long.parseLong(graceSeconds));
        dailyRepositoryProxy.save(systemStatus);
        log.info("cutDay businessDate:{}  processDate:{}", systemStatus.getBusinessDate(), systemStatus.getProcessDate());
    }

    /**
     * 日切执行
     *
     * @param extParameters 调度参数
     * @param podIndex pod分区
     * @param dailyPodSize pod数量
     * @param jobName 任务名称
     */
    public void run(int podIndex,
                    String dailyPodSize,
                    String jobName,
                    Map<String, String> extParameters) {
        try {
            int podSize = Integer.parseInt(dailyPodSize);
            ExceptionUtils.checkArgument(podIndex <= podSize, "podIndex out of range.");

            SystemStatusDO systemStatusDO =  dailyRepositoryProxy.querySystemStatus();
            ExceptionUtils.checkNotNull(systemStatusDO, "queryCutDayStatus error.");
            LocalDate processDate = systemStatusDO.getProcessDate();

            log.info("cutDay1 podIndex{} processDate:{}", podIndex, processDate);
            // ~ 构建执行参数
            Map<String, String> jobParameters = Maps.newHashMap();
            jobParameters.put(PROCESS_DATE, processDate.toString());
            if (MapUtils.isNotEmpty(extParameters)){
                jobParameters.putAll(extParameters);
            }
            // ~ 校验日切状态(日切中不允许重新触发)
            SpringBatchContext springBatchContext = jobExecutionService.loadSpringBatchContext(jobName, jobParameters);
            if (Objects.nonNull(springBatchContext)) {
                JobExecution jobExecution = springBatchContext.getJobExecution();
                //只有有master 校验当前正在执行
                if (masterPod(podIndex) && jobExecution.isRunning()) {
                    log.warn("cutDay2，jobInstance:{} JobExecution:{} is running", jobExecution.getJobInstance(), jobExecution.getId());
                    return;
                }
                // ~ 日切成功不允许重新触发
                if (BatchStatus.COMPLETED.equals(jobExecution.getStatus())) {
                    log.warn("cutDay2，jobInstance:{} JobExecution:{} is completed", jobExecution.getJobInstance(), jobExecution.getId());
                    return;
                }
            }

            // ~ podIndex 0只执行job
            if (masterPod(podIndex)) {
                try {
                    jobExecutionService.runJob(jobName, jobParameters);
                    log.info("cutDay3, create job instance finished");
                } catch (Exception e) {
                    log.warn("cutDay99 run job error.", e);
                    throw new RuntimeException(e);
                }
                return;
            }

            try {
                log.info("cutDay4, executeStepExecution {}", podIndex);
                jobExecutionService.executeStepExecution(jobName, podIndex, jobParameters, Long.valueOf(dailyWaitTime));
            } catch (InterruptedException e) {
                log.warn("cutDay99 run job step error.", e);
                throw new RuntimeException(e);
            }
        } catch (Exception e) {
            log.warn("cutDay99 run job error", e);
            throw e;
        } finally {
            // ~ 清除业务日期缓存
            BatchGlobalContext.clearBizDate();
        }
    }

    private boolean masterPod(int podIndex) {
        return MATER_POD_INX.equals(podIndex);
    }

}
