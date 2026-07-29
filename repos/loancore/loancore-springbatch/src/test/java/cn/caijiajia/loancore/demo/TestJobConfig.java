package cn.caijiajia.loancore.demo;


import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.ext.RemotePartitionHandler;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;


@Configuration
public class TestJobConfig {
    public static final String JOB_NAME = "TestReadFile";
    public static final String JOB_NAME_PROCESS = "TestProcessList";
    @Autowired
    private SpringBatchBeanUtil springBatchBeanUtil;
    @Autowired
    private TestIRemotePrepareDataProvider testRemotePrepareDataProvider;
    @Value("${dailyPodSize:1}")
    private String dailyPodSize;
    @Value("${dailyTheadSize:1}")
    private String dailyTheadSize;

    @Bean(JOB_NAME)
    public Job testJob(Step partitionStepNew, Step partitionStep) {
        JobBuilder builder = springBatchBeanUtil.createJobBuilder(JOB_NAME);
        return builder
                .start(partitionStepNew)
                .next(partitionStep)
                .build();
    }

    @Bean(JOB_NAME_PROCESS)
    public Job testProcessJob(Step partitionStepProcess) {
        JobBuilder builder = springBatchBeanUtil.createJobBuilder(JOB_NAME_PROCESS);
        return builder
                .start(partitionStepProcess)
                .build();
    }

    @Bean
    public Step partitionStep(PartitionHandler partitionHandler) {
        String name = "partitionStep";
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(name);
        return stepBuilder
                .partitioner("slaveStep", springBatchBeanUtil.getPartitioner())
                .partitionHandler(partitionHandler)
                .build();
    }

    @Bean
    public Step partitionStepNew(PartitionHandler partitionHandlerNew) {
        String name = "partitionStepNew";
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(name);
        return stepBuilder
                .partitioner("slaveStepNew", springBatchBeanUtil.getPartitioner())
                .partitionHandler(partitionHandlerNew)
                .build();
    }

    @Bean
    public Step partitionStepProcess(PartitionHandler partitionHandlerNew) {
        String name = "partitionStepProcess";
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(name);
        return stepBuilder
                .partitioner("slaveStepProcess", springBatchBeanUtil.getPartitioner())
                .partitionHandler(partitionHandlerNew)
                .build();
    }

    @Bean
    public PartitionHandler partitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(testRemotePrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyTheadSize));
        return handler;
    }

    @Bean
    public PartitionHandler partitionHandlerNew() {
        RemotePartitionHandler handler = new RemotePartitionHandler(testRemotePrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyTheadSize));
        return handler;
    }

    @Bean
    public Step slaveStep(ItemReader<List<TestBo>> testBoFlatFileItemReader, ItemProcessor<List<TestBo>, List<TestBo>> testItemNewProcess
            , ItemWriter<List<TestBo>> testItemWriter) {
        String name = "TestReadFile1";
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(name);
        return stepBuilder
                .<List<TestBo>, List<TestBo>>chunk(50)
                .reader(testBoFlatFileItemReader)
                .processor(testItemNewProcess)
                .writer(testItemWriter)
                .build();
    }

    @Bean
    public Step slaveStepNew(ItemReader<List<TestBo>> testBoFlatFileItemReaderNew, ItemProcessor<List<TestBo>, List<TestBo>> testItemProcess
            , ItemWriter<List<TestBo>> testItemWriter) {
        String name = "TestReadFileStep";
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(name);
        return stepBuilder
                .<List<TestBo>, List<TestBo>>chunk(10)
                .reader(testBoFlatFileItemReaderNew)
                .processor(testItemProcess)
                .writer(testItemWriter)
                .build();
    }

    @Bean
    public Step slaveStepProcess(ItemReader<List<TestBo>> testBoFlatFileItemReaderNew, ItemProcessor<List<TestBo>, List<TestBo>> testItemProcessList
            , ItemWriter<List<TestBo>> testItemWriter) {
        String name = "TestReadFileStep";
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(name);
        return stepBuilder
                .<List<TestBo>, List<TestBo>>chunk(50)
                .reader(testBoFlatFileItemReaderNew)
                .processor(testItemProcessList)
                .writer(testItemWriter)
                .build();
    }

    @Bean
    @StepScope
    public ItemReader testBoFlatFileItemReader() {
        return new TestBatJobDataItemReader(Integer.parseInt(dailyTheadSize), Integer.parseInt(dailyPodSize));
    }

    @Bean
    @StepScope
    public ItemReader testBoFlatFileItemReaderNew() {
        return new TestBatJobDataItemReader(Integer.parseInt(dailyTheadSize), Integer.parseInt(dailyPodSize));
    }

    @Bean
    public TestItemWriter testItemWriter() {
        return new TestItemWriter();
    }

    @Bean
    public ItemWriter testItemWriterNew() {
        return new TestItemWriter();
    }

    @Bean
    public ItemProcessor<List<TestBo>, List<TestBo>> testItemProcessList(ItemProcessor<List<TestBo>, List<TestBo>> testItemProcess, ItemProcessor<List<TestBo>, List<TestBo>> testItemNewProcess) {
        CompositeItemProcessor<List<TestBo>, List<TestBo>> compositeItemProcessor = new CompositeItemProcessor<>();
        compositeItemProcessor.setDelegates(Arrays.asList(testItemProcess, testItemNewProcess));
        return compositeItemProcessor;
    }

    @Bean
    public ItemProcessor testItemProcess() {
        return new TestItemProcess();
    }

    @Bean
    public ItemProcessor testItemNewProcess() {
        return new TestItemNewProcess();
    }
}
