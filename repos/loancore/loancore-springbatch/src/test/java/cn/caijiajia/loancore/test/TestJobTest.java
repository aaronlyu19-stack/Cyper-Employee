package cn.caijiajia.loancore.test;

import cn.caijiajia.SpringBatchBaseTest;
import cn.caijiajia.loancore.demo.TestJobConfig;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.data.BatchJobDataRepo;
import cn.caijiajia.loancore.springbatch.data.BatchJobProcessStatus;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import cn.caijiajia.loancore.springbatch.ext.RemotePartitionUtil;
import cn.caijiajia.loancore.springbatch.ext.SpringBatchContext;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;

public class TestJobTest extends SpringBatchBaseTest {

    @Autowired
    private JobExecutionService jobExecutionService;
    @Autowired
    private BatchJobDataRepo batchJobDataRepo;
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;
    @Value("${dailyPodSize:2}")
    private String dailyPodSize;


    @Test
    public void runJob() throws InterruptedException {
        Map<String, String> jobParameters = Maps.newHashMap();
        jobParameters.put("key", UUID.randomUUID().toString());
        try {
            jobExecutionService.runJob(TestJobConfig.JOB_NAME, jobParameters);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        for (int i = 1; i < Integer.parseInt(dailyPodSize); i++) {
            try {
                jobExecutionService.executeStepExecution(TestJobConfig.JOB_NAME, i, jobParameters, null);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        SpringBatchContext springBatchContext = jobExecutionService.loadSpringBatchContext(TestJobConfig.JOB_NAME, jobParameters);
        while (!Objects.nonNull(springBatchContext) || springBatchContext.getJobExecution().isRunning()) {
            springBatchContext = jobExecutionService.loadSpringBatchContext(TestJobConfig.JOB_NAME, jobParameters);
        }
        Assert.assertNotNull(springBatchContext);

        List<BatchJobData> byJobInstanceId = batchJobDataRepo.findByJobInstanceId(springBatchContext.getLastJobInstance().getInstanceId()
                , Lists.newArrayList(BatchJobProcessStatus.PROCESSING, BatchJobProcessStatus.DONE), 4, "slaveStepNew", "ds_0");
        Assert.assertNotNull(byJobInstanceId);

        Assert.assertEquals(4, springBatchContext.getStepExecutions().size());

        springBatchContext = jobExecutionService.loadSpringBatchContext(TestJobConfig.JOB_NAME, 0, jobParameters);
        assertStep(springBatchContext.getStepExecutions(), 2, BatchStatus.COMPLETED);

        springBatchContext = jobExecutionService.loadSpringBatchContext(TestJobConfig.JOB_NAME, 1, jobParameters);
        assertStep(springBatchContext.getStepExecutions(), 0, BatchStatus.COMPLETED);


        springBatchContext = jobExecutionService.loadSpringBatchContext(TestJobConfig.JOB_NAME, jobParameters);
        assertStep(springBatchContext.getStepExecutions(), 4, BatchStatus.COMPLETED);
        Assert.assertSame(springBatchContext.getJobExecution().getStatus(), BatchStatus.COMPLETED);

    }

    @Test
    public void testJobMultipleProcess() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException, InterruptedException {
        Map<String, String> jobParameters = Maps.newHashMap();
        jobParameters.put("key", UUID.randomUUID().toString());
        jobExecutionService.runJob(TestJobConfig.JOB_NAME_PROCESS, jobParameters);
        taskExecutor.execute(() -> {
            try {
                jobExecutionService.executeStepExecution(TestJobConfig.JOB_NAME, 0, jobParameters, null);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        taskExecutor.execute(() -> {
            try {
                jobExecutionService.executeStepExecution(TestJobConfig.JOB_NAME, 1, jobParameters, null);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        SpringBatchContext springBatchContext = loadData(TestJobConfig.JOB_NAME_PROCESS, jobParameters);
        Assert.assertNotNull(springBatchContext);
    }

    private void assertStep(Collection<StepExecution> stepExecutions, int size, BatchStatus batchStatus) {
        Assert.assertEquals(stepExecutions.size(), size);
        Assert.assertTrue(stepExecutions.stream().allMatch(it -> it.getStatus() == batchStatus));
    }

    @Test
    public void getPodIndex() {
        int p01 = RemotePartitionUtil.getPodIndex(":P_2_1");
        Assert.assertEquals(2, p01);
    }

}
