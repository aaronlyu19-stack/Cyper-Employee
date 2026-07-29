package cn.caijiajia.loancore.springbatch.ext;


import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

@Service
@Slf4j
public class JobExecutionService {
    @Autowired
    private SpringBatchBeanUtil springBatchBeanUtil;

    public static final String PREPARE_FINISH_FLAG = "prepareFinishFlag";


    public void runJob(String jobName,
                       Map<String, String> jobParameters) throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException, InterruptedException {
        Job job = springBatchBeanUtil.getJob(jobName);
        JobLauncher jobLauncher = springBatchBeanUtil.getJobLauncher();
        JobParametersBuilder builder = getJobParametersBuilder(jobParameters);
        jobLauncher.run(job, builder.toJobParameters());
    }

    private static JobParametersBuilder getJobParametersBuilder(Map<String, String> jobParameters) {
        JobParametersBuilder builder = new JobParametersBuilder();
        if (jobParameters != null) {
            jobParameters.forEach(builder::addString);
        }
        return builder;
    }

    private JobInstance getLatestJobInstance(String jobName) {
        JobExplorer jobExplorer = springBatchBeanUtil.getJobExplorer();
        List<JobInstance> jobInstances = jobExplorer.getJobInstances(jobName, 0, 1);
        if (CollectionUtils.isEmpty(jobInstances)) {
            return null;
        }
        return jobInstances.get(0);
    }

    /**
     * 获取任务执行状态
     *
     * @param jobName jobName
     * @param stepName stepName
     * @param jobParameters jobParameters
     * @return 0:未完成 1:已完成
     */
    public int getExecutionStatus(String jobName,
                                  String stepName,
                                  Map<String, String> jobParameters) {
        return Optional.ofNullable(getLatestJobExecution(jobName, jobParameters))
                .map(execution -> isExecutionCompleted(execution, stepName))
                .map(completed -> completed ? 1 : 0)
                .orElse(0);
    }

    /**
     * 判断任务执行是否完成
     *
     * @param jobExecution jobExecution
     * @param stepName stepName
     * @return  boolean
     */
    private boolean isExecutionCompleted(JobExecution jobExecution, String stepName) {
        if (StringUtils.isBlank(stepName)) {
            return BatchStatus.COMPLETED.equals(jobExecution.getStatus());
        }

        return jobExecution.getStepExecutions().stream()
                .filter(step -> stepName.equals(step.getStepName()))
                .findFirst()
                .map(step -> BatchStatus.COMPLETED.equals(step.getStatus()))
                .orElse(false);
    }

    /**
     * 获取最新一次的job执行信息
     *
     * @param jobName jobName
     * @param jobParameters jobParameters
     * @return JobExecution
     */
    public JobExecution getLatestJobExecution(String jobName,
                                              Map<String, String> jobParameters) {
        JobRepository jobRepository = springBatchBeanUtil.getJobRepository();
        return jobRepository.getLastJobExecution(jobName, getJobParametersBuilder(jobParameters).toJobParameters());
    }

    public SpringBatchContext loadSpringBatchContext(String jobName,
                                                     Map<String, String> jobParameters) {
        SpringBatchContext jobContext = new SpringBatchContext();
        JobExecution lastJobExecution = getLatestJobExecution(jobName, jobParameters);
        if (Objects.isNull(lastJobExecution)) {
            return null;
        }
        JobInstance latestJobInstance = lastJobExecution.getJobInstance();
        jobContext.setLastJobInstance(latestJobInstance);
        JobExplorer jobExplorer = springBatchBeanUtil.getJobExplorer();
        List<JobExecution> jobExecutions = jobExplorer.getJobExecutions(jobContext.getLastJobInstance());
        jobContext.setJobExecution(jobExecutions.get(0));
        Collection<StepExecution> stepExecutions = jobContext.getJobExecution().getStepExecutions();
        jobContext.setStepExecutions(stepExecutions);
        return jobContext;
    }

    public SpringBatchContext loadSpringBatchContext(String jobName, Integer podIndex, Map<String, String> jobParameters) {
        SpringBatchContext springBatchContext = loadSpringBatchContext(jobName, jobParameters);
        if (Objects.isNull(springBatchContext)) {
            return null;
        }
        Collection<StepExecution> stepExecutions = springBatchContext.getStepExecutions();
        Optional<StepExecution> first = stepExecutions.stream()
                .filter(stepExecution -> BatchStatus.FAILED.equals(stepExecution.getStatus())).findFirst();
        if (first.isPresent()) {
            throw new RuntimeException("任务执行失败");
        }
        List<StepExecution> collect = stepExecutions.stream()
                .filter(it -> podIndex.equals(RemotePartitionUtil.getPodIndex(it.getStepName()))).collect(Collectors.toList());
        springBatchContext.setStepExecutions(collect);
        return springBatchContext;
    }

    public void executeStepExecution(String jobName, Integer podIndex, Map<String, String> jobParameters, Long waitTime) throws InterruptedException {
        if (waitTime == null) {
            waitTime = 1000L;
        }
        while (true) {
            log.info("ExeStep0 POD:{} ", podIndex);
            SpringBatchContext springBatchContext = loadSpringBatchContext(jobName, podIndex, jobParameters);
            // ~ job未创建等待
            if (Objects.isNull(springBatchContext) || Objects.isNull(springBatchContext.getJobExecution())) {
                log.info("ExeStep1，wait job execution pod:{}", podIndex);
                Thread.sleep(waitTime);
                continue;
            }

            JobExecution jobExecution = springBatchContext.getJobExecution();
            // ~ job已经创建，并且到达终态，终止
            if (!jobExecution.isRunning()) {
                log.info("ExeStep2，jobExecution end pod:{}", podIndex);
                return;
            }
            // ~ 加载当前pod的执行器
            Collection<StepExecution> stepExecutions = springBatchContext.getStepExecutions();
            // ~ 如果执行器未创建等待
            if (CollectionUtils.isEmpty(stepExecutions)) {
                log.info("ExeStep3，wait step execution pod:{} jobExecution:{}", podIndex, jobExecution.getId());
                Thread.sleep(waitTime);
                continue;
            }
            // ~ job 已创建但是未到终态，判断当前节点下的步骤是否完成
            Optional<StepExecution> finishFlag = stepExecutions.stream()
                    .filter(stepExecution -> !(BatchStatus.FAILED.equals(stepExecution.getStatus()) || BatchStatus.COMPLETED.equals(stepExecution.getStatus()) || BatchStatus.STOPPED.equals(stepExecution.getStatus()) || BatchStatus.ABANDONED.equals(stepExecution.getStatus())))
                    .findAny();
            if (!finishFlag.isPresent()) {
                log.info("ExeStep4，step execution finished pod:{} jobExecution:{}", podIndex, jobExecution.getId());
                Thread.sleep(waitTime);
                continue;
            }
            // ~ 存在待执行的步骤，判断当前节点数据是否准备完成
            StepExecution stepExecution = finishFlag.get();
            String prepareFinishFlag = stepExecution.getExecutionContext().getString(PREPARE_FINISH_FLAG, Boolean.FALSE.toString());
            if (Boolean.FALSE.toString().equals(prepareFinishFlag)) {
                log.info("ExeStep5，wait step prepare data pod:{} jobExecution:{}", podIndex, jobExecution.getId());
                Thread.sleep(waitTime);
                continue;
            }
            // ~ 执行器触发
            runCurrentPodExecutions(stepExecutions);

        }
    }


    public void runCurrentPodExecutions(Collection<StepExecution> stepExecutions) {
        if (CollectionUtils.isEmpty(stepExecutions)) {
            return;
        }
        TaskExecutor taskExecutor = springBatchBeanUtil.getTaskExecutor();
        CountDownLatch latch = new CountDownLatch(stepExecutions.size());
        stepExecutions.forEach(
                stepExecution -> taskExecutor.execute(new TaskExecuteHandler(latch, stepExecution))
        );
        //包装运行时异常
        waitDataProvideFinish(latch);
    }

    @AllArgsConstructor
    protected final class TaskExecuteHandler implements Runnable {

        private CountDownLatch latch;
        private StepExecution stepExecution;

        @Override
        public void run() {
            try {
                executeOneStep(stepExecution);
            } catch (Exception e) {
                log.warn("[{}]任务执行失败", stepExecution.getStepName());
                throw e;
            } finally {
                latch.countDown();
            }
        }

        private void executeOneStep(StepExecution execution) {
            String stepBeanName = RemotePartitionUtil.getStepBeanName(execution.getStepName());
            Step step = springBatchBeanUtil.getStep(stepBeanName);
            try {
                step.execute(execution);
            } catch (JobInterruptedException e) {
                //TODO 仔细确认结合重试等
                execution.setStatus(BatchStatus.FAILED);
                execution.setExitStatus(ExitStatus.FAILED);
                JobRepository jobRepository = springBatchBeanUtil.getJobRepository();
                jobRepository.update(execution);
                log.error("executeOneStep error. {} {}", execution.getJobExecution().getJobInstance().getJobName(), execution.getStepName(), e);
            }
        }
    }

    private void waitDataProvideFinish(CountDownLatch latch) {
        try {
            latch.await();
        } catch (Exception e) {
            log.error("线程中断");
        }
    }

}
