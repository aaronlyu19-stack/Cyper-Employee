package cn.caijiajia.loancore.loancorebatch.processor.daily;

import cn.caijiajia.loancore.loancorebatch.context.BuybackContext;
import cn.caijiajia.loancore.loancorebatch.context.CompensateContext;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.loancorebatch.context.SummaryContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.buyback.*;
import cn.caijiajia.loancore.loancorebatch.processor.daily.compensate.*;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDayDataItemReader;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDayDataItemWriter;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDayPrepareDataProvider;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.CutDaySkipListener;
import cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process.*;
import cn.caijiajia.loancore.loancorebatch.processor.daily.summary.*;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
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
 * 日终批处理作业配置类
 * <p>
 * 该配置类定义了日终跑批任务的完整处理流程，包括：
 * 1. 日切处理（cutDayStep）
 * 2. 账户客户统计（summaryStep）
 * 3. 代偿处理（compensateStep）
 * 4. 回购处理（buybackStep）
 * <p>
 * 特殊处理逻辑：
 * - 无担保订单：只执行 loadCutDayDataProcess、outAccountItemProcess 和 acctingItemProcess
 * - 有担保订单：执行所有处理器
 *
 * @author zfl
 * @date 2024/9/24 13:50
 */
@Configuration
public class DailyCuttingJobConfig {

    @Autowired
    private SpringBatchBeanUtil springBatchBeanUtil;
    @Autowired
    private CutDayPrepareDataProvider cutDayPrepareDataProvider;
    @Autowired
    private SummaryPrepareDataProvider summaryPrepareDataProvider;
    @Autowired
    private CompensatePrepareDataProvider compensatePrepareDataProvider;
    @Autowired
    private BuybackPrepareDataProvider buybackPrepareDataProvider;

    @Value("${dailyRetryLimit:3}")
    private String dailyRetryLimit;

    @Value("${dailyCommitInterval:100}")
    private String dailyCommitInterval;

    @Value("${compensateCommitInterval:100}")
    private String compensateCommitInterval;

    @Value("${buybackCommitInterval:100}")
    private String buybackCommitInterval;

    @Value("${dailySkipLimit:10}")
    private String dailySkipLimit;
    @Value("${dailyPodSize:1}")
    private String dailyPodSize;
    @Value("${dailyThreadSize:1}")
    private String dailyThreadSize;

    @Value("${summaryCommitInterval:10}")
    private String summaryCommitInterval;

    public static final String JOB_NAME = "DailyCuttingJob";
    public static final String CUT_DAY_STEP = "cutDayStep";
    public static final String SUMMARY_STEP = "summaryStep";
    public static final String COMPENSATE_STEP = "compensateStep";
    public static final String BUYBACK_STEP = "buybackStep";
    public static final String CUT_DAY_SLAVE_STEP = "cutDaySlaveStep";
    public static final String SUMMARY_SLAVE_STEP = "summarySlaveStep";
    public static final String COMPENSATE_SLAVE_STEP = "compensateSlaveStep";
    public static final String BUYBACK_SLAVE_STEP = "buybackSlaveStep";


    /**
     * 日终跑批
     *
     * @param cutDayStep     日切
     * @param summaryStep    账户客户统计
     * @param compensateStep 代偿
     * @param buybackStep    回购
     * @return job
     */
    @Bean(JOB_NAME)
    public Job runJOb(@Qualifier("cutDayStep") Step cutDayStep, @Qualifier("summaryStep") Step summaryStep, @Qualifier("compensateStep") Step compensateStep, @Qualifier("buybackStep") Step buybackStep) {
        JobBuilder builder = springBatchBeanUtil.createJobBuilder(JOB_NAME);
        return builder
                .start(cutDayStep)
                .next(compensateStep)
                .next(buybackStep)
                .next(summaryStep)
                .build();
    }


    /**
     * 日切主Step
     * 使用分区器将数据分割后并行处理
     *
     * @param cutDayPartitionHandler 日切分区处理器
     * @return 日切Step
     */
    @Bean
    public Step cutDayStep(@Qualifier("cutDayPartitionHandler") PartitionHandler cutDayPartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(CUT_DAY_STEP);
        return stepBuilder
                .partitioner(CUT_DAY_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(cutDayPartitionHandler)
                .build();
    }

    /**
     * 代偿主Step
     * 使用分区器将数据分割后并行处理
     *
     * @param compensatePartitionHandler 代偿分区处理器
     * @return 代偿Step
     */
    @Bean
    public Step compensateStep(@Qualifier("compensatePartitionHandler") PartitionHandler compensatePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(COMPENSATE_STEP);
        return stepBuilder
                .partitioner(COMPENSATE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(compensatePartitionHandler)
                .build();
    }

    /**
     * 回购
     *
     * @param buybackPartitionHandler 回购Handler
     * @return 回购step
     */
    @Bean
    public Step buybackStep(@Qualifier("buybackPartitionHandler") PartitionHandler buybackPartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(BUYBACK_STEP);
        return stepBuilder
                .partitioner(BUYBACK_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(buybackPartitionHandler)
                .build();
    }

    /**
     * 统计主Step
     * 使用分区器将数据分割后并行处理
     *
     * @param summaryPartitionHandler 统计分区处理器
     * @return 统计Step
     */
    @Bean
    public Step summaryStep(@Qualifier("summaryPartitionHandler") PartitionHandler summaryPartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(SUMMARY_STEP);
        return stepBuilder
                .partitioner(SUMMARY_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(summaryPartitionHandler)
                .build();
    }


    /**
     * 日切分区处理器
     * 配置远程分区处理的网格大小
     *
     * @return 日切分区处理器
     */
    @Bean
    public PartitionHandler cutDayPartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(cutDayPrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

    /**
     * 统计分区处理器
     * 配置远程分区处理的网格大小
     *
     * @return 统计分区处理器
     */
    @Bean
    public PartitionHandler summaryPartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(summaryPrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

    /**
     * 代偿分区处理器
     * 配置远程分区处理的网格大小
     *
     * @return 代偿分区处理器
     */
    @Bean
    public PartitionHandler compensatePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(compensatePrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

    /**
     * 回购Handler
     *
     * @return 回购Handler
     */
    @Bean
    public PartitionHandler buybackPartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(buybackPrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

    @Bean
    public Step cutDaySlaveStep(@Qualifier("cutDayDataItemReader") ItemReader<ProcessData<CutDayContext, CutDayContext>> cutDayDataItemReader,
                                @Qualifier("cutDayRouteProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayRouteProcess,
                                @Qualifier("cutDayDataItemWriter") ItemWriter<ProcessData<CutDayContext, CutDayContext>> cutDayDataItemWriter,
                                @Qualifier("cutDaySkipListener") CutDaySkipListener cutDaySkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(CUT_DAY_SLAVE_STEP);
        return stepBuilder
                .<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>>chunk(Integer.parseInt(dailyCommitInterval))
                .processor(cutDayRouteProcess)
                .reader(cutDayDataItemReader)
                .writer(cutDayDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(dailyRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(dailySkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((StepExecutionListener) cutDaySkipListener)
                .listener((SkipListener<? super ProcessData<CutDayContext, CutDayContext>, ? super ProcessData<CutDayContext, CutDayContext>>) cutDaySkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();

    }

    @Bean
    public Step compensateSlaveStep(@Qualifier("compensateDataItemReader") ItemReader<List<CompensateContext>> compensateDataItemReader,
                                    @Qualifier("compensateDataItemProcess") ItemProcessor<List<CompensateContext>, List<CompensateContext>> compensateDataItemProcess,
                                    @Qualifier("compensateDataItemWriter") ItemWriter<List<CompensateContext>> compensateDataItemWriter,
                                    @Qualifier("compensateSkipListener") CompensateSkipListener compensateSkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(COMPENSATE_SLAVE_STEP);
        return stepBuilder
                .<List<CompensateContext>, List<CompensateContext>>chunk(Integer.parseInt(compensateCommitInterval))
                .reader(compensateDataItemReader)
                .processor(compensateDataItemProcess)
                .writer(compensateDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(dailyRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(dailySkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((SkipListener<? super List<CompensateContext>, ? super List<CompensateContext>>) compensateSkipListener)
                .listener((StepExecutionListener) compensateSkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }

    /**
     * 回购slaveStep
     *
     * @param buybackDataItemReader  回购reader
     * @param buybackDataItemProcess 回购process
     * @param buybackDataItemWriter  回购writer
     * @param buybackSkipListener    回购skipListener
     * @return 回购slaveStep
     */
    @Bean
    public Step buybackSlaveStep(@Qualifier("buybackDataItemReader") ItemReader<List<BuybackContext>> buybackDataItemReader,
                                 @Qualifier("buybackDataItemProcess") ItemProcessor<List<BuybackContext>, List<BuybackContext>> buybackDataItemProcess,
                                 @Qualifier("buybackDataItemWriter") ItemWriter<List<BuybackContext>> buybackDataItemWriter,
                                 @Qualifier("buybackSkipListener") BuybackSkipListener buybackSkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(BUYBACK_SLAVE_STEP);
        return stepBuilder
                .<List<BuybackContext>, List<BuybackContext>>chunk(Integer.parseInt(buybackCommitInterval))
                .reader(buybackDataItemReader)
                .processor(buybackDataItemProcess)
                .writer(buybackDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(dailyRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(dailySkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((SkipListener<? super List<BuybackContext>, ? super List<BuybackContext>>) buybackSkipListener)
                .listener((StepExecutionListener) buybackSkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }

    @Bean
    public Step summarySlaveStep(@Qualifier("summaryDataItemReader") ItemReader<List<SummaryContext>> summaryDataItemReader,
                                 @Qualifier("summaryDataItemProcess") ItemProcessor<List<SummaryContext>, List<SummaryContext>> summaryDataItemProcess,
                                 @Qualifier("summaryDataItemWriter") ItemWriter<List<SummaryContext>> summaryDataItemWriter,
                                 @Qualifier("summarySkipListener") SummarySkipListener summarySkipListener) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(SUMMARY_SLAVE_STEP);
        return stepBuilder
                .<List<SummaryContext>, List<SummaryContext>>chunk(Integer.parseInt(summaryCommitInterval))
                .reader(summaryDataItemReader)
                .processor(summaryDataItemProcess)
                .writer(summaryDataItemWriter)
                .faultTolerant()
                .retryLimit(Integer.parseInt(dailyRetryLimit)) // 设置重试次数
                .retry(OptimisticLockException.class) // 指定重试异常类型
                .retry(StaleObjectStateException.class)
                .retry(Throwable.class)
                .skipLimit(Integer.parseInt(dailySkipLimit)) // 设置跳过的最大数量
                .skip(Throwable.class) // 指定跳过异常类型
                .listener((SkipListener<? super List<SummaryContext>, ? super List<SummaryContext>>) summarySkipListener)
                .listener((StepExecutionListener) summarySkipListener)
                .transactionManager(new ResourcelessTransactionManager())
                .build();
    }


    @Bean
    @StepScope
    public ItemReader cutDayDataItemReader() {
        return new CutDayDataItemReader(Integer.parseInt(dailyThreadSize), Integer.parseInt(dailyPodSize));
    }

    @Bean
    public ItemProcessor penaltyDataItemProcess() {
        return new PenaltyDataItemProcess();
    }

    @Bean
    public ItemProcessor outAccountItemProcess() {
        return new OutAccountItemProcess();
    }

    @Bean
    public ItemProcessor loadCutDayDataProcess() {
        return new LoadCutDayDataProcess();
    }

    @Bean
    public ItemProcessor addTermExtDataProcess() {
        return new AddTermExtDataProcess();
    }



    @Bean
    public ItemProcessor shiftOverDueStageDataItemProcess() {
        return new ShiftOverDueStageDataItemProcess();
    }

    @Bean
    public ItemProcessor prepareCompensateProcess() {
        return new PrepareCompensateProcess();
    }

    /**
     * 回购预处理process
     *
     * @return 回购预处理process
     */
    @Bean
    public ItemProcessor prepareBuybackProcess() {
        return new PrepareBuybackProcess();
    }

    /**
     * 账户处理process
     *
     * @return 账户处理process
     */
    @Bean
    public ItemProcessor acctingItemProcess() {
        return new AcctingItemProcess();
    }


    /**
     * 账户处理writer
     *
     * @return 账户处理writer
     */
    @Bean
    @StepScope
    public ItemWriter cutDayDataItemWriter() {
        return new CutDayDataItemWriter();
    }


    @Bean
    public ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayProcess(
            @Qualifier("acctingItemProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> acctingItemProcess,
            @Qualifier("outAccountItemProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> outAccountItemProcess,
            @Qualifier("shiftOverDueStageDataItemProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> shiftOverDueStageDataItemProcess,
            @Qualifier("prepareCompensateProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> prepareCompensateProcess,
            @Qualifier("prepareBuybackProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> prepareBuybackProcess,
            @Qualifier("penaltyDataItemProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> penaltyDataItemProcess) {
        CompositeItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> compositeItemProcessor = new CompositeItemProcessor<>();
        compositeItemProcessor.setDelegates(Arrays.asList(
                outAccountItemProcess
                , shiftOverDueStageDataItemProcess
                , acctingItemProcess
                , prepareCompensateProcess
                , penaltyDataItemProcess
                , prepareBuybackProcess));
        return compositeItemProcessor;
    }

    /**
     * 无担保订单的日切处理process
     * 只执行加载、出账和计提三个步骤
     * @param acctingItemProcess    计提执行器
     * @param outAccountItemProcess 出账执行器
     * @param addTermExtDataProcess 添加展期数据执行器
     * @return 无担保账户处理process
     */
    @Bean
    public ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayNoGuaranteeProcess(
            @Qualifier("addTermExtDataProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> addTermExtDataProcess,
            @Qualifier("acctingItemProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> acctingItemProcess,
            @Qualifier("outAccountItemProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> outAccountItemProcess) {
        CompositeItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> compositeItemProcessor = new CompositeItemProcessor<>();
        compositeItemProcessor.setDelegates(Arrays.asList(
                addTermExtDataProcess,
                outAccountItemProcess
                , acctingItemProcess));
        return compositeItemProcessor;
    }

    /**
     * 日切路由处理器 - 根据担保类型动态选择处理器
     * 无担保订单：使用cutDayNoGuaranteeProcess
     * 有担保订单：使用cutDayProcess
     *
     * @param cutDayProcess            有担保订单处理器
     * @param cutDayNoGuaranteeProcess 无担保订单处理器
     * @return 路由处理器
     */
    @Bean
    public ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayRouteProcess(
            @Qualifier("loadCutDayDataProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> loadCutDayDataProcess,
            @Qualifier("cutDayProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayProcess,
            @Qualifier("cutDayNoGuaranteeProcess") ItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> cutDayNoGuaranteeProcess) {
        CompositeItemProcessor<ProcessData<CutDayContext, CutDayContext>, ProcessData<CutDayContext, CutDayContext>> compositeItemProcessor = new CompositeItemProcessor<>();
        compositeItemProcessor.setDelegates(Arrays.asList(
                loadCutDayDataProcess
                , new CutDayRouteProcessor(cutDayProcess, cutDayNoGuaranteeProcess)));
        return compositeItemProcessor;
    }


    /**
     * 账户处理Reader
     *
     * @return 账户处理Reader
     */
    @Bean
    @StepScope
    public ItemReader summaryDataItemReader() {
        return new SummaryDataItemReader(Integer.parseInt(dailyThreadSize), Integer.parseInt(dailyPodSize));
    }

    /**
     * 账户处理process
     *
     * @return 账户处理process
     */
    @Bean
    public ItemProcessor summaryDataItemProcess() {
        return new SummaryDataItemProcess();
    }

    /**
     * 账户处理Writer
     *
     * @return 账户处理Writer
     */
    @Bean
    @StepScope
    public ItemWriter summaryDataItemWriter() {
        return new SummaryDataItemWriter();
    }

    /**
     * 账户处理Reader
     *
     * @return 账户处理Reader
     */
    @Bean
    @StepScope
    public ItemReader compensateDataItemReader() {
        return new CompensateDataItemReader(Integer.parseInt(dailyThreadSize), Integer.parseInt(dailyPodSize));
    }

    /**
     * 账户处理process
     *
     * @return 账户处理process
     */
    @Bean
    public ItemProcessor compensateDataItemProcess() {
        return new CompensateDataItemProcess();
    }

    /**
     * 账户处理Writer
     *
     * @return 账户处理Writer
     */
    @Bean
    @StepScope
    public ItemWriter compensateDataItemWriter() {
        return new CompensateDataItemWriter();
    }

    /**
     * 回购Reader
     *
     * @return 回购Reader
     */
    @Bean
    @StepScope
    public ItemReader buybackDataItemReader() {
        return new BuybackDataItemReader(Integer.parseInt(dailyThreadSize), Integer.parseInt(dailyPodSize));
    }

    /**
     * 回购ItemProcess
     *
     * @return 回购ItemProcess
     */
    @Bean
    public ItemProcessor buybackDataItemProcess() {
        return new BuybackDataItemProcess();
    }

    /**
     * 回购Writer
     *
     * @return 回购Writer
     */
    @Bean
    @StepScope
    public ItemWriter buybackDataItemWriter() {
        return new BuybackDataItemWriter();
    }

    /**
     * 账户处理SkipListener
     *
     * @return 账户处理SkipListener
     */
    @Bean
    @StepScope
    public CutDaySkipListener cutDaySkipListener() {
        return new CutDaySkipListener();
    }

    /**
     * 账户处理SkipListener
     *
     * @return 账户处理SkipListener
     */
    @Bean
    @StepScope
    public SummarySkipListener summarySkipListener() {
        return new SummarySkipListener();
    }

    /**
     * 账户处理SkipListener
     *
     * @return 账户处理SkipListener
     */
    @Bean
    @StepScope
    public CompensateSkipListener compensateSkipListener() {
        return new CompensateSkipListener();
    }

    /**
     * 回购SkipListener
     *
     * @return 回购SkipListener
     */
    @Bean
    @StepScope
    public BuybackSkipListener buybackSkipListener() {
        return new BuybackSkipListener();
    }


}
