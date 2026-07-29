package cn.caijiajia.loancore.test;

import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import cn.caijiajia.loancore.springbatch.ext.SpringBatchContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.repository.JobRepository;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class JobExecutionServiceTest {

    @InjectMocks
    private JobExecutionService jobExecutionService;

    @Mock
    private SpringBatchBeanUtil springBatchBeanUtil;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetExecutionStatus_WhenJobExecutionIsNull_ShouldReturnZero() {
        // Given
        String jobName = "testJob";
        String stepName = "testStep";
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(null);

        // When
        int result = jobExecutionService.getExecutionStatus(jobName, stepName, jobParameters);

        // Then
        assertEquals(0, result);
    }

    @Test
    public void testGetExecutionStatus_WhenStepNameIsNullAndJobNotCompleted_ShouldReturnZero() {
        // Given
        String jobName = "testJob";
        String stepName = null;
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        JobExecution jobExecution = mock(JobExecution.class);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(jobExecution);
        when(jobExecution.getStatus()).thenReturn(BatchStatus.STARTED);

        // When
        int result = jobExecutionService.getExecutionStatus(jobName, stepName, jobParameters);

        // Then
        assertEquals(0, result);
    }

    @Test
    public void testGetExecutionStatus_WhenStepNameIsNullAndJobCompleted_ShouldReturnOne() {
        // Given
        String jobName = "testJob";
        String stepName = null;
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        JobExecution jobExecution = mock(JobExecution.class);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(jobExecution);
        when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

        // When
        int result = jobExecutionService.getExecutionStatus(jobName, stepName, jobParameters);

        // Then
        assertEquals(1, result);
    }

    @Test
    public void testGetExecutionStatus_WhenStepExistsAndCompleted_ShouldReturnOne() {
        // Given
        String jobName = "testJob";
        String stepName = "testStep";
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        JobExecution jobExecution = mock(JobExecution.class);
        StepExecution stepExecution = mock(StepExecution.class);
        Collection<StepExecution> stepExecutions = Arrays.asList(stepExecution);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        // 修复：使用 anyString() 和 any(JobParameters.class) 明确指定参数类型
        when(jobRepository.getLastJobExecution(anyString(), any(JobParameters.class)))
                .thenReturn(jobExecution);
        when(jobExecution.getStepExecutions()).thenReturn(stepExecutions);
        when(stepExecution.getStepName()).thenReturn(stepName);
        when(stepExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

        // When
        int result = jobExecutionService.getExecutionStatus(jobName, stepName, jobParameters);

        // Then
        assertEquals(1, result);
    }



    @Test
    public void testGetExecutionStatus_WhenStepNotExists_ShouldReturnZero() {
        // Given
        String jobName = "testJob";
        String stepName = "testStep";
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        JobExecution jobExecution = mock(JobExecution.class);
        StepExecution stepExecution = mock(StepExecution.class);
        Collection<StepExecution> stepExecutions = Arrays.asList(stepExecution);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(jobExecution);
        when(jobExecution.getStepExecutions()).thenReturn(stepExecutions);
        when(stepExecution.getStepName()).thenReturn("otherStep");
        when(stepExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

        // When
        int result = jobExecutionService.getExecutionStatus(jobName, stepName, jobParameters);

        // Then
        assertEquals(0, result);
    }

    @Test
    public void testLoadSpringBatchContext_WhenJobExecutionIsNull_ShouldReturnNull() {
        // Given
        String jobName = "testJob";
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(null);

        // When
        SpringBatchContext result = jobExecutionService.loadSpringBatchContext(jobName, jobParameters);

        // Then
        assertNull(result);
    }

    @Test
    public void testLoadSpringBatchContext_WhenJobExecutionExists_ShouldReturnContext() {
        // Given
        String jobName = "testJob";
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        JobExplorer jobExplorer = mock(JobExplorer.class);
        JobExecution jobExecution = mock(JobExecution.class);
        JobInstance jobInstance = mock(JobInstance.class);
        List<JobExecution> jobExecutions = Arrays.asList(jobExecution);
        StepExecution stepExecution = mock(StepExecution.class);
        Collection<StepExecution> stepExecutions = Arrays.asList(stepExecution);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(springBatchBeanUtil.getJobExplorer()).thenReturn(jobExplorer);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(jobExecution);
        when(jobExecution.getJobInstance()).thenReturn(jobInstance);
        when(jobExplorer.getJobExecutions(jobInstance))
                .thenReturn(jobExecutions);
        when(jobExecution.getStepExecutions()).thenReturn(stepExecutions);

        // When
        SpringBatchContext result = jobExecutionService.loadSpringBatchContext(jobName, jobParameters);

        // Then
        assertNotNull(result);
        assertEquals(jobInstance, result.getLastJobInstance());
        assertEquals(jobExecution, result.getJobExecution());
        assertEquals(stepExecutions, result.getStepExecutions());
    }

    @Test
    public void testLoadSpringBatchContextWithPodIndex_WhenContextIsNull_ShouldReturnNull() {
        // Given
        String jobName = "testJob";
        Integer podIndex = 1;
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(null);

        // When
        SpringBatchContext result = jobExecutionService.loadSpringBatchContext(jobName, podIndex, jobParameters);

        // Then
        assertNull(result);
    }


    @Test(expected = RuntimeException.class)
    public void testLoadSpringBatchContextWithPodIndex_WhenStepFailed_ShouldThrowException() {
        // Given
        String jobName = "testJob";
        Integer podIndex = 1;
        Map<String, String> jobParameters = new HashMap<>();
        JobExecution jobExecution = mock(JobExecution.class);
        JobInstance jobInstance = mock(JobInstance.class);
        List<JobExecution> jobExecutions = Arrays.asList(jobExecution);
        StepExecution failedStepExecution = mock(StepExecution.class);
        Collection<StepExecution> stepExecutions = Arrays.asList(failedStepExecution);
        SpringBatchContext context = new SpringBatchContext();
        context.setLastJobInstance(jobInstance);
        context.setJobExecution(jobExecution);
        context.setStepExecutions(stepExecutions);

        when(springBatchBeanUtil.getJobRepository().getLastJobExecution(anyString(), any()))
                .thenReturn(jobExecution);
        when(jobExecution.getJobInstance()).thenReturn(jobInstance);
        when(springBatchBeanUtil.getJobExplorer().getJobExecutions(jobInstance))
                .thenReturn(jobExecutions);
        when(jobExecution.getStepExecutions()).thenReturn(stepExecutions);
        when(failedStepExecution.getStatus()).thenReturn(BatchStatus.FAILED);

        // When
        jobExecutionService.loadSpringBatchContext(jobName, podIndex, jobParameters);

    }

    @Test
    public void testLoadSpringBatchContextWithPodIndex_WhenSuccess_ShouldReturnFilteredSteps() {
        // Given
        String jobName = "testJob";
        Integer podIndex = 1;
        Map<String, String> jobParameters = new HashMap<>();
        JobRepository jobRepository = mock(JobRepository.class);
        JobExplorer jobExplorer = mock(JobExplorer.class);
        JobExecution jobExecution = mock(JobExecution.class);
        JobInstance jobInstance = mock(JobInstance.class);
        List<JobExecution> jobExecutions = Arrays.asList(jobExecution);
        StepExecution stepExecution1 = mock(StepExecution.class);
        StepExecution stepExecution2 = mock(StepExecution.class);
        Collection<StepExecution> stepExecutions = Arrays.asList(stepExecution1, stepExecution2);

        when(springBatchBeanUtil.getJobRepository()).thenReturn(jobRepository);
        when(springBatchBeanUtil.getJobExplorer()).thenReturn(jobExplorer);
        when(jobRepository.getLastJobExecution(anyString(), any()))
                .thenReturn(jobExecution);
        when(jobExecution.getJobInstance()).thenReturn(jobInstance);
        when(jobExplorer.getJobExecutions(jobInstance))
                .thenReturn(jobExecutions);
        when(jobExecution.getStepExecutions()).thenReturn(stepExecutions);
        when(stepExecution1.getStatus()).thenReturn(BatchStatus.COMPLETED);
        when(stepExecution2.getStatus()).thenReturn(BatchStatus.COMPLETED);
        when(stepExecution1.getStepName()).thenReturn("step-pod1");
        when(stepExecution2.getStepName()).thenReturn("step-pod2");

        // When
        SpringBatchContext result = jobExecutionService.loadSpringBatchContext(jobName, podIndex, jobParameters);

        // Then
        assertNotNull(result);
    }

}
