package cn.caijiajia.loancore.springbatch.ext;

import cn.caijiajia.loancore.springbatch.config.ErrorResponseEnum;
import cn.caijiajia.loancore.springbatch.config.SpringBatchBeanUtil;
import cn.caijiajia.loancore.springbatch.ext.processor.provider.IRemotePrepareDataProvider;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.partition.support.AbstractPartitionHandler;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Slf4j
public class RemotePartitionHandler extends AbstractPartitionHandler {
    private final IRemotePrepareDataProvider dataProvider;
    @Autowired
    private SpringBatchBeanUtil springBatchBeanUtil;
    @Autowired
    private JobExecutionService jobExecutionService;

    private final long waitTime;


    public RemotePartitionHandler(IRemotePrepareDataProvider dataProvider, Long waitTime) {
        this.dataProvider = dataProvider;
        this.waitTime = waitTime == null ? 1000 : waitTime;
    }

    @Override
    protected Set<StepExecution> doHandle(StepExecution stepExecution, Set<StepExecution> stepExecutions) {
        TaskExecutor taskExecutor = springBatchBeanUtil.getTaskExecutor();
        Map<String, JdbcTemplate> allJdbcTemplateMap = springBatchBeanUtil.getAllJdbcTemplateMap();
        //准备数据
        if (dataProvider != null && CollectionUtils.isNotEmpty(stepExecutions)) {
            CountDownLatch latch = new CountDownLatch(allJdbcTemplateMap.size());
            allJdbcTemplateMap.forEach(
                    (k, v) -> {
                        Future<String> future = ((ThreadPoolTaskExecutor) taskExecutor).submit(new PartitionDataHandler(latch, k, v, stepExecution, stepExecutions));
                        try {
                            future.get();
                        } catch (Exception e) {
                            log.warn("执行失败", e);
                            throw new RuntimeException(e);
                        }
                    }
            );
            //等待数据准备完成
            waitDataProvideFinish(latch);
        }
        // ~ 数据准备完成更新数据准备完成标记到 BATCH_STEP_EXECUTION_CONTEXT
        JobRepository jobRepository = springBatchBeanUtil.getJobRepository();
        stepExecutions.forEach(step -> {
            step.getExecutionContext().put(JobExecutionService.PREPARE_FINISH_FLAG, Boolean.TRUE.toString());
            jobRepository.updateExecutionContext(step);
        });
        //过滤当前pod要执行的stepExecution
        List<StepExecution> currentStepExecutions = stepExecutions.stream()
                .filter(it -> Integer.valueOf(0).equals(RemotePartitionUtil.getPodIndex(it.getStepName())))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(currentStepExecutions)) {
            throw new CjjServerException(ErrorResponseEnum.SLAVE_STEP_EMPTY.getCode(), ErrorResponseEnum.SLAVE_STEP_EMPTY.getMsgTemplate());
        }
        // ~ 执行当前任务
        jobExecutionService.runCurrentPodExecutions(currentStepExecutions);
        // ~ 获取执行状态，阻塞等待所有任务是否完成,所有任务完成后再返回
        return getStepExecutionsStatus(stepExecutions);
    }

    /**
     * 获取执行状态
     *
     * @param stepExecutions 全部执行器
     * @return 最新执行器
     */
    private Set<StepExecution> getStepExecutionsStatus(Set<StepExecution> stepExecutions) {
        JobExplorer jobExplorer = springBatchBeanUtil.getJobExplorer();
        Set<StepExecution> finishExecutions = Sets.newHashSet();
        while (true) {
            stepExecutions.stream()
                    .filter(step -> !finishExecutions.contains(step))
                    .forEach(step -> {
                        StepExecution newStepExecution = jobExplorer.getStepExecution(step.getJobExecutionId(), step.getId());
                        BatchStatus status = newStepExecution.getStatus();
                        if ((BatchStatus.FAILED.equals(status) || BatchStatus.COMPLETED.equals(status) || BatchStatus.STOPPED.equals(status) || BatchStatus.ABANDONED.equals(status))) {
                            finishExecutions.add(newStepExecution);
                        }
                    });
            log.info("总数量:{},完成Execution数量:{}",stepExecutions.size(),finishExecutions.size());
            if (finishExecutions.size() == stepExecutions.size()) {
                return finishExecutions;
            }
            try {
                Thread.sleep(waitTime);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @AllArgsConstructor
    protected final class PartitionDataHandler implements Callable<String> {

        private CountDownLatch latch;
        private String databaseName;

        private JdbcTemplate jdbcTemplate;
        private StepExecution stepExecution;
        private Set<StepExecution> stepExecutions;

//        @Override
//        public void run() {
//            try {
//                dataProvider.prepare(stepExecution.getJobExecution(), stepExecutions, databaseName, jdbcTemplate);
//            } catch (Exception e) {
//                log.warn("准备数据执行出错,databaseSuffix:{}", databaseName);
//                throw e;
//            } finally {
//                latch.countDown();
//            }
//        }

        @Override
        public String call() {
            try {
                dataProvider.prepare(stepExecution.getJobExecution(), stepExecutions, databaseName, jdbcTemplate);
                log.info("准备数据完成");
                return "Task completed successfully!";
            } catch (Exception e) {
                log.warn("准备数据执行出错,databaseSuffix:{}", databaseName);
                throw e;
            } finally {
                latch.countDown();
            }
        }
    }

    private void waitDataProvideFinish(CountDownLatch latch) {
        try {
            log.info("线程释放开始");
            latch.await();
            log.info("线程释放完成");
        } catch (Exception e) {
            log.error("线程中断");
        }
    }

}
