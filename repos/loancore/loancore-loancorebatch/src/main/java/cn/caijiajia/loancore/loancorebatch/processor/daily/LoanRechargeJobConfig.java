package cn.caijiajia.loancore.loancorebatch.processor.daily;

import cn.caijiajia.loancore.loancorebatch.context.*;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDayDataItemReader;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDayDataItemWriter;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDaySkipListener;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.LoadCutDayDataProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.OutAccountItemProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.ShiftOverDueStageDataItemProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener.CompensateFileSkipListener;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener.LendFileSkipListener;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener.LoanFileSkipListener;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.listener.RepayFileSkipListener;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.CompensateFileDataItemProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.LendFileDataProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.LoanFileDataProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.process.RepayFileDataProcess;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.provider.*;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader.CompensateFileDataItemReader;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader.LendFileDataItemReader;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader.LoanFileDataItemReader;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader.RepayFileDataItemReader;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.CompensateFileDataItemWrite;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.LendFileDataItemWriter;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.LoanFileDataItemWriter;
import cn.caijiajia.loancore.loancorebatch.processor.daily.file.writer.RepayFileDataItemWriter;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.ext.RemotePartitionHandler;
import org.hibernate.StaleObjectStateException;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.batch.support.transaction.ResourcelessTransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.persistence.OptimisticLockException;
import java.util.Arrays;
import java.util.List;

/**
 * 账务回灌调度配置
 *
 * @author wangzhicheng
 **/
@Configuration
public class LoanRechargeJobConfig {

    @Autowired
    private SpringBatchBeanUtil springBatchBeanUtil;
    @Autowired
    private LendFilePrepareDataProvider lendFilePrepareDataProvider;
    @Autowired
    private LoanFilePrepareDataProvider loanFilePrepareDataProvider;
    @Autowired
    private RepayFilePrepareDataProvider repayFilePrepareDataProvider;
    @Autowired
    private FileCutDayPrepareDataProvider cutDayPrepareDataProvider;
    @Autowired
    private CompensateFilePrepareDataProvider compensateFilePrepareDataProvider;

    @Value("${rechargePodSize:3}")
    private String rechargePodSize;
    @Value("${rechargePodStepSize:100}")
    private String rechargePodStepSize;
    @Value("${rechargeThreadSize:1}")
    private String rechargeThreadSize;

    @Value("${rechargeCommitInterval:1}")
    private String rechargeCommitInterval;
    @Value("${rechargeRetryLimit:1}")
    private String rechargeRetryLimit;
    @Value("${rechargeSkipLimit:10}")
    private String rechargeSkipLimit;

    public static final String JOB_NAME = "LoanRechargeJob";
    public static final String LEND_FILE_STEP = "lendFileStep";
    public static final String LOAN_FILE_STEP = "loanFileStep";
    public static final String REPAY_FILE_STEP = "repayFileStep";
    public static final String COMPENSATE_FILE_STEP = "compensateFileStep";
    public static final String LEND_FILE_SLAVE_STEP = "lendFileSlaveStep";
    public static final String LOAN_FILE_SLAVE_STEP = "loanFileSlaveStep";
    public static final String REPAY_FILE_SLAVE_STEP = "repayFileSlaveStep";
    public static final String COMPENSATE_FILE_SLAVE_STEP = "compensateFileSlaveStep";
    public static final String OUT_ACCOUNT_AND_SHIFT_OVERDUE_SLAVE_STEP = "outAccountAndShiftOverdueSlaveStep";

    /**
     * 账务文件回灌流程
     * 1.放款文件处理
     * 2.还款入账+还款计划调整
     * 3.还款计划调整（未还款借据）
     * 4.逾期结转
     * 5.客户账户统计
     *
     * @param lendFileStep                  借款文件处理步骤
     * @param loanFileStep                  分期计划处理步骤
     * @param repayFileStep                 还款文件处理步骤
     * @param outAccountAndShiftOverdueStep 出账、逾期结转步骤
     * @param compensateFileStep             代偿文件处理步骤
     * @param summaryStep                   客户账户统计步骤
     * @return Job
     */
    @Bean(JOB_NAME)
    public Job runJOb(Step lendFileStep,
                      Step loanFileStep,
                      Step repayFileStep,
                      Step compensateFileStep,
                      Step outAccountAndShiftOverdueStep,
                      Step summaryStep) {
        JobBuilder builder = springBatchBeanUtil.createJobBuilder(JOB_NAME);
        return builder
                .start(lendFileStep)
                .next(repayFileStep)
                .next(loanFileStep)
                .next(compensateFileStep)
                .next(outAccountAndShiftOverdueStep)
                .next(summaryStep)
                .build();
    }

    /**
     * lendFileStep
     *
     * @param lendFilePartitionHandler lendFilePartitionHandler
     * @return Step
     */
    @Bean
    public Step lendFileStep(PartitionHandler lendFilePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(LEND_FILE_STEP);
        return stepBuilder
                .partitioner(LEND_FILE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(lendFilePartitionHandler)
                .build();
    }

    /**
     * loanFileStep
     *
     * @param loanFilePartitionHandler loanFilePartitionHandler
     * @return Step
     */
    @Bean
    public Step loanFileStep(PartitionHandler loanFilePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(LOAN_FILE_STEP);
        return stepBuilder
                .partitioner(LOAN_FILE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(loanFilePartitionHandler)
                .build();
    }

    /**
     * repayFileStep
     *
     * @param repayFilePartitionHandler repayFilePartitionHandler
     * @return Step
     */
    @Bean
    public Step repayFileStep(PartitionHandler repayFilePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(REPAY_FILE_STEP);
        return stepBuilder
                .partitioner(REPAY_FILE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(repayFilePartitionHandler)
                .build();
    }

    /**
     * repayFileStep
     *
     * @param compensateFilePartitionHandler compensateFilePartitionHandler
     * @return Step
     */
    @Bean
    public Step compensateFileStep(PartitionHandler compensateFilePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(COMPENSATE_FILE_STEP);
        return stepBuilder
                .partitioner(COMPENSATE_FILE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(compensateFilePartitionHandler)
                .build();
    }

    /**
     * outAccountAndShiftOverdueStep
     *
     * @param outAccountAndShiftOverduePartitionHandler outAccountAndShiftOverduePartitionHandler
     * @return Step
     */
    @Bean
    public Step outAccountAndShiftOverdueStep(PartitionHandler outAccountAndShiftOverduePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(OUT_ACCOUNT_AND_SHIFT_OVERDUE_SLAVE_STEP);
        return stepBuilder
                .partitioner(OUT_ACCOUNT_AND_SHIFT_OVERDUE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(outAccountAndShiftOverduePartitionHandler)
                .build();
    }

    /**
     * lendFileSlaveStep
     *
     * @param lendFileDataItemReader lendFileDataItemReader
     * @param lendFileProcess        lendFileProcess
     * @param lendFileDataItemWriter lendFileDataItemWriter
     * @param lendFileSkipListener   lendFileSkipListener
     * @return Step
     */
    @Bean
    public Step lendFileSlaveStep(ItemReader<List<LendFileContext>> lendFileDataItemReader,
                                  ItemProcessor<List<LendFileContext>, List<LendFileContext>> lendFileProcess,
                                  ItemWriter<List<LendFileContext>> lendFileDataItemWriter,
                                  LendFileSkipListener lendFileSkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(LEND_FILE_SLAVE_STEP);
        return stepBuilder
                .<List<LendFileContext>, List<LendFileContext>>chunk(Integer.parseInt(rechargeCommitInterval))
                .reader(lendFileDataItemReader)
                .processor(lendFileProcess)
                .writer(lendFileDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(rechargeRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(rechargeSkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((StepExecutionListener) lendFileSkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }

    /**
     * loanFileSlaveStep
     *
     * @param loanFileDataItemReader loanFileDataItemReader
     * @param loanFileProcess        loanFileProcess
     * @param loanFileDataItemWriter loanFileDataItemWriter
     * @param loanFileSkipListener   loanFileSkipListener
     * @return
     */
    @Bean
    public Step loanFileSlaveStep(ItemReader<List<LoanFileContext>> loanFileDataItemReader,
                                  ItemProcessor<List<LoanFileContext>, List<LoanFileContext>> loanFileProcess,
                                  ItemWriter<List<LoanFileContext>> loanFileDataItemWriter,
                                  LoanFileSkipListener loanFileSkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(LOAN_FILE_SLAVE_STEP);
        return stepBuilder
                .<List<LoanFileContext>, List<LoanFileContext>>chunk(Integer.parseInt(rechargeCommitInterval))
                .reader(loanFileDataItemReader)
                .processor(loanFileProcess)
                .writer(loanFileDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(rechargeRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(rechargeSkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((StepExecutionListener) loanFileSkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }

    /**
     * repayFileSlaveStep
     *
     * @param repayFileDataItemReader repayFileDataItemReader
     * @param repayFileProcess        repayFileProcess
     * @param repayFileDataItemWriter repayFileDataItemWriter
     * @param repayFileSkipListener   repayFileSkipListener
     * @return Step
     */
    @Bean
    public Step repayFileSlaveStep(ItemReader<List<RepayFileContext>> repayFileDataItemReader,
                                   ItemProcessor<List<RepayFileContext>, List<RepayFileContext>> repayFileProcess,
                                   ItemWriter<List<RepayFileContext>> repayFileDataItemWriter,
                                   RepayFileSkipListener repayFileSkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(REPAY_FILE_SLAVE_STEP);
        return stepBuilder
                .<List<RepayFileContext>, List<RepayFileContext>>chunk(Integer.parseInt(rechargeCommitInterval))
                .reader(repayFileDataItemReader)
                .processor(repayFileProcess)
                .writer(repayFileDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(rechargeRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(rechargeSkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((StepExecutionListener) repayFileSkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }

    /**
     * compensateFileSlaveStep
     *
     * @param compensateFileDataItemReader compensateFileDataItemReader
     * @param compensateFileDataItemProcess compensateFileDataItemProcess
     * @param compensateFileDataItemWrite compensateFileDataItemWrite
     * @param compensateFileSkipListener compensateFileSkipListener
     * @return Step
     */
    @Bean
    public Step compensateFileSlaveStep(ItemReader<List<CompensateFileContext>> compensateFileDataItemReader,
                                        ItemProcessor<List<CompensateFileContext>, List<CompensateFileContext>> compensateFileDataItemProcess,
                                        ItemWriter<List<CompensateFileContext>> compensateFileDataItemWrite,
                                        CompensateFileSkipListener compensateFileSkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(COMPENSATE_FILE_SLAVE_STEP);
        return stepBuilder
                .<List<CompensateFileContext>, List<CompensateFileContext>>chunk(Integer.parseInt(rechargeCommitInterval))
                .reader(compensateFileDataItemReader)
                .processor(compensateFileDataItemProcess)
                .writer(compensateFileDataItemWrite)
                .faultTolerant()
                .retryLimit(Integer.parseInt(rechargeRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(rechargeSkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((StepExecutionListener) compensateFileSkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }


    /**
     * outAccountAndShiftOverdueSlaveStep
     *
     * @param fileCutDayDataItemReader fileCutDayDataItemReader
     * @param fileCutDayProcess        fileCutDayProcess
     * @param fileCutDayDataItemWriter fileCutDayDataItemWriter
     * @param cutDaySkipListener       cutDaySkipListener
     * @return Step
     */
    @Bean
    public Step outAccountAndShiftOverdueSlaveStep(ItemReader<List<CutDayContext>> fileCutDayDataItemReader,
                                                   ItemProcessor<List<CutDayContext>, List<CutDayContext>> fileCutDayProcess,
                                                   ItemWriter<List<CutDayContext>> fileCutDayDataItemWriter,
                                                   CutDaySkipListener cutDaySkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(OUT_ACCOUNT_AND_SHIFT_OVERDUE_SLAVE_STEP);
        return stepBuilder
                .<List<CutDayContext>, List<CutDayContext>>chunk(Integer.parseInt(rechargeCommitInterval))
                .reader(fileCutDayDataItemReader)
                .processor(fileCutDayProcess)
                .writer(fileCutDayDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(rechargeRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(rechargeSkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((StepExecutionListener) cutDaySkipListener)
                .listener((SkipListener<? super List<CutDayContext>, ? super List<CutDayContext>>) cutDaySkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }

    /**
     * lendFileDataItemReader
     *
     * @return ItemReader
     */
    @Bean
    @StepScope
    public ItemReader lendFileDataItemReader() {
        return new LendFileDataItemReader(Integer.parseInt(rechargeThreadSize), Integer.parseInt(rechargePodSize));
    }

    /**
     * lendFileProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor lendFileProcess() {
        return new LendFileDataProcess();
    }

    /**
     * lendFileDataItemWriter
     *
     * @return ItemWriter
     */
    @Bean
    @StepScope
    public ItemWriter lendFileDataItemWriter() {
        return new LendFileDataItemWriter();
    }

    /**
     * lendFilePartitionHandler
     *
     * @return PartitionHandler
     */
    @Bean
    public PartitionHandler lendFilePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(lendFilePrepareDataProvider, null);
        handler.setGridSize(getGridSize());
        return handler;
    }

    /**
     * loanFileDataItemReader
     *
     * @return ItemReader
     */
    @Bean
    @StepScope
    public ItemReader loanFileDataItemReader() {
        return new LoanFileDataItemReader(Integer.parseInt(rechargeThreadSize), Integer.parseInt(rechargePodSize));
    }

    /**
     * loanFileProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor loanFileProcess() {
        return new LoanFileDataProcess();
    }

    /**
     * loanFileDataItemWriter
     *
     * @return ItemWriter
     */
    @Bean
    @StepScope
    public ItemWriter loanFileDataItemWriter() {
        return new LoanFileDataItemWriter();
    }

    /**
     * loanFilePartitionHandler
     *
     * @return PartitionHandler
     */
    @Bean
    public PartitionHandler loanFilePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(loanFilePrepareDataProvider, null);
        handler.setGridSize(getGridSize());
        return handler;
    }

    /**
     * repayFileDataItemReader
     *
     * @return ItemReader
     */
    @Bean
    @StepScope
    public ItemReader repayFileDataItemReader() {
        return new RepayFileDataItemReader(Integer.parseInt(rechargeThreadSize), Integer.parseInt(rechargePodSize));
    }

    /**
     * repayFileProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor repayFileProcess() {
        return new RepayFileDataProcess();
    }


    /**
     * repayFileDataItemWriter
     *
     * @return ItemWriter
     */
    @Bean
    @StepScope
    public ItemWriter repayFileDataItemWriter() {
        return new RepayFileDataItemWriter();
    }

    /**
     * repayFileDataItemReader
     *
     * @return ItemReader
     */
    @Bean
    @StepScope
    public ItemReader compensateFileDataItemReader() {
        return new CompensateFileDataItemReader(Integer.parseInt(rechargeThreadSize), Integer.parseInt(rechargePodSize));
    }

    /**
     * repayFileProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor compensateFileDataItemProcess() {
        return new CompensateFileDataItemProcess();
    }

    /**
     * compensateFileDataItemWrite
     *
     * @return ItemWriter
     */
    @Bean
    @StepScope
    public ItemWriter compensateFileDataItemWrite() {
        return new CompensateFileDataItemWrite();
    }


    /**
     * repayFilePartitionHandler
     *
     * @return PartitionHandler
     */
    @Bean
    public PartitionHandler repayFilePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(repayFilePrepareDataProvider, null);
        handler.setGridSize(getGridSize());
        return handler;
    }

    /**
     * compensateFilePartitionHandler
     *
     * @return PartitionHandler
     */
    @Bean
    public PartitionHandler compensateFilePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(compensateFilePrepareDataProvider, null);
        handler.setGridSize(getGridSize());
        return handler;
    }

    /**
     * outAccountAndShiftOverduePartitionHandler
     *
     * @return PartitionHandler
     */
    @Bean
    public PartitionHandler outAccountAndShiftOverduePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(cutDayPrepareDataProvider, null);
        handler.setGridSize(getGridSize());
        return handler;
    }

    /**
     * fileCutDayDataItemReader
     *
     * @return ItemReader
     */
    @Bean
    @StepScope
    public ItemReader fileCutDayDataItemReader() {
        return new CutDayDataItemReader(Integer.parseInt(rechargeThreadSize), Integer.parseInt(rechargePodSize));
    }

    /**
     * fileCutDayProcess
     *
     * @param loadFileCutDayDataProcess            loadFileCutDayDataProcess
     * @param fileOutAccountItemProcess            fileOutAccountItemProcess
     * @param fileShiftOverDueStageDataItemProcess fileShiftOverDueStageDataItemProcess
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor<List<CutDayContext>, List<CutDayContext>> fileCutDayProcess(
            @Qualifier("loadFileCutDayDataProcess") ItemProcessor<List<CutDayContext>, List<CutDayContext>> loadFileCutDayDataProcess,
            @Qualifier("fileOutAccountItemProcess") ItemProcessor<List<CutDayContext>, List<CutDayContext>> fileOutAccountItemProcess,
            @Qualifier("fileShiftOverDueStageDataItemProcess") ItemProcessor<List<CutDayContext>, List<CutDayContext>> fileShiftOverDueStageDataItemProcess) {
        CompositeItemProcessor<List<CutDayContext>, List<CutDayContext>> compositeItemProcessor = new CompositeItemProcessor<>();
        compositeItemProcessor.setDelegates(Arrays.asList(loadFileCutDayDataProcess, fileOutAccountItemProcess, fileShiftOverDueStageDataItemProcess));
        return compositeItemProcessor;
    }

    /**
     * fileOutAccountItemProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor fileOutAccountItemProcess() {
        return new OutAccountItemProcess();
    }

    /**
     * fileShiftOverDueStageDataItemProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor fileShiftOverDueStageDataItemProcess() {
        return new ShiftOverDueStageDataItemProcess();
    }

    /**
     * loadFileCutDayDataProcess
     *
     * @return ItemProcessor
     */
    @Bean
    public ItemProcessor loadFileCutDayDataProcess() {
        return new LoadCutDayDataProcess();
    }

    /**
     * fileCutDayDataItemWriter
     *
     * @return ItemWriter
     */
    @Bean
    @StepScope
    public ItemWriter fileCutDayDataItemWriter() {
        return new CutDayDataItemWriter();
    }

    /**
     * outAccountAndShiftOverdueSkipListener
     *
     * @return CutDaySkipListener
     */
    @Bean
    @StepScope
    public CutDaySkipListener outAccountAndShiftOverdueSkipListener() {
        return new CutDaySkipListener();
    }

    /**
     * lendFileSkipListener
     *
     * @return LendFileSkipListener
     */
    @Bean
    @StepScope
    public LendFileSkipListener lendFileSkipListener() {
        return new LendFileSkipListener();
    }

    /**
     * loanFileSkipListener
     *
     * @return LoanFileSkipListener
     */
    @Bean
    @StepScope
    public LoanFileSkipListener loanFileSkipListener() {
        return new LoanFileSkipListener();
    }

    /**
     * repayFileSkipListener
     *
     * @return RepayFileSkipListener
     */
    @Bean
    @StepScope
    public RepayFileSkipListener repayFileSkipListener() {
        return new RepayFileSkipListener();
    }

    /**
     * compensateFileSkipListener
     *
     * @return compensateFileSkipListener
     */
    @Bean
    @StepScope
    public CompensateFileSkipListener compensateFileSkipListener() {
        return new CompensateFileSkipListener();
    }

    /**
     * getGridSize
     *
     * @return gridSize
     */
    private Integer getGridSize() {
        return Integer.parseInt(rechargePodSize) * Integer.parseInt(rechargePodStepSize) + Integer.parseInt(rechargeThreadSize);
    }
}
