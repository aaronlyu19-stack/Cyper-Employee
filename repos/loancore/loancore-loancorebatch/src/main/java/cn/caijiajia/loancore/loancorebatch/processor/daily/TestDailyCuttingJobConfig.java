package cn.caijiajia.loancore.loancorebatch.processor.daily;

import cn.caijiajia.loancore.loancorebatch.processor.daily.test.TestBuybackPrepareDataProvider;
import cn.caijiajia.loancore.loancorebatch.processor.daily.test.TestCompensatePrepareDataProvider;
import cn.caijiajia.loancore.loancorebatch.processor.daily.test.TestCutDayPrepareDataProvider;
import cn.caijiajia.loancore.loancorebatch.processor.daily.test.TestSummaryPrepareDataProvider;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.ext.RemotePartitionHandler;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.partition.PartitionHandler;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zfl
 * @date 2024/9/24 13:50
 */
@Configuration
public class TestDailyCuttingJobConfig {

    @Autowired
    private SpringBatchBeanUtil springBatchBeanUtil;
    @Autowired
    private TestCutDayPrepareDataProvider testCutDayPrepareDataProvider;
    @Autowired
    private TestSummaryPrepareDataProvider testSummaryPrepareDataProvider;
    @Autowired
    private TestCompensatePrepareDataProvider testCompensatePrepareDataProvider;
    @Autowired
    private TestBuybackPrepareDataProvider testBuybackPrepareDataProvider;
    @Value("${dailyPodSize:1}")
    private String dailyPodSize;
    @Value("${dailyThreadSize:1}")
    private String dailyThreadSize;


    public static final String JOB_NAME = "TestDailyCuttingJob";
    public static final String CUT_DAY_STEP = "testCutDayStep";
    public static final String SUMMARY_STEP = "testSummaryStep";

    public static final String COMPENSATE_STEP = "testCompensateStep";
    public static final String BUYBACK_STEP = "testBuybackStep";
    public static final String CUT_DAY_SLAVE_STEP = "cutDaySlaveStep";
    public static final String SUMMARY_SLAVE_STEP = "summarySlaveStep";
    public static final String COMPENSATE_SLAVE_STEP = "compensateSlaveStep";
    public static final String BUYBACK_SLAVE_STEP = "buybackSlaveStep";


    /**
     * 日终跑批
     * @param testCutDayStep        日切
     * @param testSummaryStep       账户客户统计
     * @param testCompensateStep    代偿
     * @param testBuybackStep       回购
     * @return  job
     */
    @Bean(JOB_NAME)
    public Job runJOb(Step testCutDayStep, Step testSummaryStep, Step testCompensateStep, Step testBuybackStep) {
        JobBuilder builder = springBatchBeanUtil.createJobBuilder(JOB_NAME);
        return builder
                .start(testCutDayStep)
                .next(testCompensateStep)
                .next(testBuybackStep)
                .next(testSummaryStep)
                .build();
    }


    @Bean(CUT_DAY_STEP)
    public Step testCutDayStep(@Qualifier("testCutDayPartitionHandler") PartitionHandler testCutDayPartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(CUT_DAY_STEP);
        return stepBuilder
                .partitioner(CUT_DAY_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(testCutDayPartitionHandler)
                .build();
    }

    @Bean(SUMMARY_STEP)
    public Step testSummaryStep(@Qualifier("testSummaryPartitionHandler") PartitionHandler testSummaryPartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(SUMMARY_STEP);
        return stepBuilder
                .partitioner(SUMMARY_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(testSummaryPartitionHandler)
                .build();
    }

    @Bean(COMPENSATE_STEP)
    public Step testCompensateStep(@Qualifier("testCompensatePartitionHandler") PartitionHandler testCompensatePartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(COMPENSATE_STEP);
        return stepBuilder
                .partitioner(COMPENSATE_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(testCompensatePartitionHandler)
                .build();
    }
    /**
     * 回购step
     * @param testBuybackPartitionHandler 回购Handler
     * @return  回购step
     */
    @Bean(BUYBACK_STEP)
    public Step testBuybackStep(@Qualifier("testBuybackPartitionHandler") PartitionHandler testBuybackPartitionHandler) {
        StepBuilder stepBuilder = springBatchBeanUtil.createStepBuilder(BUYBACK_STEP);
        return stepBuilder
                .partitioner(BUYBACK_SLAVE_STEP, springBatchBeanUtil.getPartitioner())
                .partitionHandler(testBuybackPartitionHandler)
                .build();
    }


    @Bean("testCutDayPartitionHandler")
    public PartitionHandler testCutDayPartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(testCutDayPrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

    @Bean("testSummaryPartitionHandler")
    public PartitionHandler testSummaryPartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(testSummaryPrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

    @Bean("testCompensatePartitionHandler")
    public PartitionHandler testCompensatePartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(testCompensatePrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }
    /**
     * 回购Handler
     * @return  回购Handler
     */
    @Bean("testBuybackPartitionHandler")
    public PartitionHandler testBuybackPartitionHandler() {
        RemotePartitionHandler handler = new RemotePartitionHandler(testBuybackPrepareDataProvider, null);
        handler.setGridSize(Integer.parseInt(dailyPodSize) * 100 + Integer.parseInt(dailyThreadSize));
        return handler;
    }

}
